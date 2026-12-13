package com.estoque.service;

import com.estoque.dto.DashboardResponse;
import com.estoque.dto.MovimentacaoRequest;
import com.estoque.dto.MovimentacaoResponse;
import com.estoque.exception.RecursoNaoEncontradoException;
import com.estoque.exception.RegraNegocioException;
import com.estoque.model.Movimentacao;
import com.estoque.model.Produto;
import com.estoque.model.TipoMovimentacao;
import com.estoque.repository.MovimentacaoRepository;
import com.estoque.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EstoqueService {

    private final ProdutoRepository produtoRepository;
    private final MovimentacaoRepository movimentacaoRepository;

    public EstoqueService(ProdutoRepository produtoRepository,
                          MovimentacaoRepository movimentacaoRepository) {
        this.produtoRepository = produtoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }

    public List<Produto> listar(String busca) {
        if (busca == null || busca.isBlank()) {
            return produtoRepository.findAll();
        }
        return produtoRepository.findByNomeContainingIgnoreCase(busca.trim());
    }

    public Produto buscar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado: " + id));
    }

    public Produto criar(Produto produto) {
        produto.setId(null);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long id, Produto dados) {
        Produto existente = buscar(id);
        existente.setNome(dados.getNome());
        existente.setCategoria(dados.getCategoria());
        existente.setPreco(dados.getPreco());
        existente.setQuantidade(dados.getQuantidade());
        existente.setEstoqueMinimo(dados.getEstoqueMinimo());
        return produtoRepository.save(existente);
    }

    @Transactional
    public void excluir(Long id) {
        Produto produto = buscar(id);
        movimentacaoRepository.deleteByProdutoId(produto.getId());
        produtoRepository.delete(produto);
    }

    @Transactional
    public MovimentacaoResponse movimentar(MovimentacaoRequest req, String usuario) {
        Produto produto = buscar(req.produtoId());

        if (req.tipo() == TipoMovimentacao.SAIDA) {
            if (produto.getQuantidade() < req.quantidade()) {
                throw new RegraNegocioException(
                        "Estoque insuficiente. Disponível: " + produto.getQuantidade());
            }
            produto.setQuantidade(produto.getQuantidade() - req.quantidade());
        } else {
            produto.setQuantidade(produto.getQuantidade() + req.quantidade());
        }
        produtoRepository.save(produto);

        Movimentacao mov = new Movimentacao();
        mov.setProduto(produto);
        mov.setTipo(req.tipo());
        mov.setQuantidade(req.quantidade());
        mov.setDataHora(LocalDateTime.now());
        mov.setUsuario(usuario);
        movimentacaoRepository.save(mov);

        return paraResposta(mov);
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> ultimasMovimentacoes() {
        return movimentacaoRepository.findTop20ByOrderByDataHoraDesc()
                .stream()
                .map(this::paraResposta)
                .toList();
    }

    public DashboardResponse dashboard() {
        List<Produto> produtos = produtoRepository.findAll();

        long totalItens = produtos.stream().mapToLong(Produto::getQuantidade).sum();
        BigDecimal valorTotal = produtos.stream()
                .map(p -> p.getPreco().multiply(BigDecimal.valueOf(p.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long baixo = produtos.stream()
                .filter(p -> p.getQuantidade() <= p.getEstoqueMinimo())
                .count();

        return new DashboardResponse(produtos.size(), totalItens, valorTotal, baixo);
    }

    private MovimentacaoResponse paraResposta(Movimentacao m) {
        return new MovimentacaoResponse(
                m.getId(),
                m.getProduto().getId(),
                m.getProduto().getNome(),
                m.getTipo(),
                m.getQuantidade(),
                m.getDataHora(),
                m.getUsuario());
    }
}