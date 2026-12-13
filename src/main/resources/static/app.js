    let auth = null;          // { header, username, admin }
let grafico = null;       // instância do Chart.js
let produtos = [];        // lista atual de produtos (para editar)

const $ = (id) => document.getElementById(id);

const moeda = (v) =>
  Number(v).toLocaleString("pt-BR", { style: "currency", currency: "BRL" });

// Evita injeção de HTML (XSS) ao montar as tabelas
const esc = (s) =>
  String(s ?? "").replace(/[&<>"']/g, (c) =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));

/* ------------------------- Chamadas à API ------------------------- */

async function chamarApi(caminho, opcoes = {}) {
  const resposta = await fetch("/api" + caminho, {
    ...opcoes,
    headers: {
      "Content-Type": "application/json",
      // Faz o Spring responder 401 sem abrir o popup nativo do navegador
      "X-Requested-With": "XMLHttpRequest",
      Authorization: auth.header,
    },
  });

  if (resposta.status === 401) {
    sair();
    throw new Error("Sessão inválida. Faça login novamente.");
  }
  if (resposta.status === 403) throw new Error("Você não tem permissão para esta ação.");
  if (resposta.status === 204) return null;

  const dados = await resposta.json().catch(() => null);
  if (!resposta.ok) throw new Error((dados && dados.erro) || "Erro " + resposta.status);
  return dados;
}

function mostrarMensagem(texto, erro = false) {
  const el = $("mensagem");
  el.textContent = texto;
  el.className = "mensagem" + (erro ? " erro-msg" : "");
  setTimeout(() => el.classList.add("oculto"), 3500);
}

/* ------------------------- Login / Logout ------------------------- */

async function entrar(evento) {
  evento.preventDefault();
  const usuario = $("login-usuario").value.trim();
  const senha = $("login-senha").value;
  const header = "Basic " + btoa(usuario + ":" + senha);

  try {
    const resp = await fetch("/api/me", {
      headers: { Authorization: header, "X-Requested-With": "XMLHttpRequest" },
    });
    if (!resp.ok) throw new Error("Usuário ou senha inválidos.");
    const eu = await resp.json();

    auth = { header, username: eu.username, admin: eu.admin };
    $("login-erro").textContent = "";
    $("tela-login").classList.add("oculto");
    $("tela-app").classList.remove("oculto");
    $("usuario-logado").textContent = eu.username + (eu.admin ? " (ADMIN)" : " (USER)");
    $("painel-produto").classList.toggle("oculto", !eu.admin);

    await carregarTudo();
  } catch (e) {
    $("login-erro").textContent = e.message;
  }
}

function sair() {
  auth = null;
  $("login-senha").value = "";
  $("tela-app").classList.add("oculto");
  $("tela-login").classList.remove("oculto");
}

/* ------------------------- Carregamento ------------------------- */

async function carregarTudo() {
  await carregarProdutos();
  await Promise.all([carregarDashboard(), carregarMovimentacoes()]);
}

async function carregarProdutos() {
  const busca = $("busca").value.trim();
  produtos = await chamarApi("/produtos" + (busca ? "?busca=" + encodeURIComponent(busca) : ""));

  $("tabela-produtos").innerHTML = produtos.map((p) => {
    const baixo = p.quantidade <= p.estoqueMinimo;
    const acoes = auth.admin
      ? `<button onclick="editarProduto(${p.id})">Editar</button>
         <button class="perigo" onclick="excluirProduto(${p.id})">Excluir</button>`
      : "-";
    return `<tr class="${baixo ? "linha-alerta" : ""}">
      <td>${p.id}</td>
      <td>${esc(p.nome)}</td>
      <td>${esc(p.categoria)}</td>
      <td>${moeda(p.preco)}</td>
      <td>${p.quantidade}${baixo ? ' <span class="badge">baixo</span>' : ""}</td>
      <td>${p.estoqueMinimo}</td>
      <td>${acoes}</td>
    </tr>`;
  }).join("");

  $("mov-produto").innerHTML = produtos
    .map((p) => `<option value="${p.id}">${esc(p.nome)} (${p.quantidade})</option>`)
    .join("");
}

async function carregarDashboard() {
  const resumo = await chamarApi("/dashboard");
  $("card-produtos").textContent = resumo.totalProdutos;
  $("card-itens").textContent = resumo.totalItens;
  $("card-valor").textContent = moeda(resumo.valorTotal);
  $("card-baixo").textContent = resumo.estoqueBaixo;

  const todos = await chamarApi("/produtos");
  desenharGrafico(todos);
}

function desenharGrafico(lista) {
  const dados = {
    labels: lista.map((p) => p.nome),
    datasets: [
      { label: "Quantidade", data: lista.map((p) => p.quantidade), backgroundColor: "#2563eb" },
      { label: "Estoque mínimo", data: lista.map((p) => p.estoqueMinimo), backgroundColor: "#f59e0b" },
    ],
  };
  if (grafico) {
    grafico.data = dados;
    grafico.update();
    return;
  }
  grafico = new Chart($("grafico"), {
    type: "bar",
    data: dados,
    options: { responsive: true, scales: { y: { beginAtZero: true } } },
  });
}

async function carregarMovimentacoes() {
  const lista = await chamarApi("/movimentacoes");
  $("tabela-mov").innerHTML = lista.map((m) => {
    const data = new Date(m.dataHora).toLocaleString("pt-BR");
    const classe = m.tipo === "ENTRADA" ? "entrada" : "saida";
    return `<tr>
      <td>${data}</td>
      <td>${esc(m.produtoNome)}</td>
      <td class="${classe}">${m.tipo}</td>
      <td>${m.quantidade}</td>
      <td>${esc(m.usuario)}</td>
    </tr>`;
  }).join("");
}

/* ------------------------- Produtos (CRUD) ------------------------- */

async function salvarProduto(evento) {
  evento.preventDefault();
  const id = $("produto-id").value;
  const corpo = {
    nome: $("produto-nome").value.trim(),
    categoria: $("produto-categoria").value.trim(),
    preco: parseFloat($("produto-preco").value),
    quantidade: parseInt($("produto-quantidade").value, 10),
    estoqueMinimo: parseInt($("produto-minimo").value, 10),
  };

  try {
    await chamarApi(id ? "/produtos/" + id : "/produtos", {
      method: id ? "PUT" : "POST",
      body: JSON.stringify(corpo),
    });
    limparFormulario();
    mostrarMensagem("Produto salvo com sucesso!");
    await carregarTudo();
  } catch (e) {
    mostrarMensagem(e.message, true);
  }
}

function editarProduto(id) {
  const p = produtos.find((x) => x.id === id);
  if (!p) return;
  $("produto-id").value = p.id;
  $("produto-nome").value = p.nome;
  $("produto-categoria").value = p.categoria || "";
  $("produto-preco").value = p.preco;
  $("produto-quantidade").value = p.quantidade;
  $("produto-minimo").value = p.estoqueMinimo;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

async function excluirProduto(id) {
  if (!confirm("Excluir este produto e suas movimentações?")) return;
  try {
    await chamarApi("/produtos/" + id, { method: "DELETE" });
    mostrarMensagem("Produto excluído.");
    await carregarTudo();
  } catch (e) {
    mostrarMensagem(e.message, true);
  }
}

function limparFormulario() {
  $("produto-form").reset();
  $("produto-id").value = "";
}

/* ------------------------- Movimentações ------------------------- */

async function registrarMovimentacao(evento) {
  evento.preventDefault();
  const corpo = {
    produtoId: parseInt($("mov-produto").value, 10),
    tipo: $("mov-tipo").value,
    quantidade: parseInt($("mov-quantidade").value, 10),
  };
  try {
    await chamarApi("/movimentacoes", { method: "POST", body: JSON.stringify(corpo) });
    $("mov-form").reset();
    mostrarMensagem("Movimentação registrada!");
    await carregarTudo();
  } catch (e) {
    mostrarMensagem(e.message, true);
  }
}

/* ------------------------- Eventos ------------------------- */

$("login-form").addEventListener("submit", entrar);
$("btn-sair").addEventListener("click", sair);
$("produto-form").addEventListener("submit", salvarProduto);
$("btn-cancelar").addEventListener("click", limparFormulario);
$("mov-form").addEventListener("submit", registrarMovimentacao);
$("busca").addEventListener("input", () => carregarProdutos().catch(() => {}));