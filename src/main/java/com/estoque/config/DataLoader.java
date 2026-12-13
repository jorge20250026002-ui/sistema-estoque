package com.estoque.config;

import com.estoque.model.Produto;
import com.estoque.model.Usuario;
import com.estoque.repository.ProdutoRepository;
import com.estoque.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ProdutoRepository produtoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UsuarioRepository usuarioRepository,
                      ProdutoRepository produtoRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.produtoRepository = produtoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.findByUsername("admin").isEmpty()) {
            usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"), "ADMIN"));
        }
        if (usuarioRepository.findByUsername("user").isEmpty()) {
            usuarioRepository.save(new Usuario("user", passwordEncoder.encode("user123"), "USER"));
        }

        if (produtoRepository.count() == 0) {
            criarProduto("Teclado Mecânico", "Periféricos", "249.90", 15, 5);
            criarProduto("Mouse Gamer", "Periféricos", "129.90", 8, 10);
            criarProduto("Monitor 24\"", "Monitores", "899.00", 6, 3);
            criarProduto("Cabo HDMI 2m", "Cabos", "29.90", 40, 15);
            criarProduto("Headset USB", "Áudio", "179.90", 2, 5);
        }
    }

    private void criarProduto(String nome, String categoria, String preco, int qtd, int minimo) {
        Produto p = new Produto();
        p.setNome(nome);
        p.setCategoria(categoria);
        p.setPreco(new BigDecimal(preco));
        p.setQuantidade(qtd);
        p.setEstoqueMinimo(minimo);
        produtoRepository.save(p);
    }
}