import mermaid from "https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs";

mermaid.initialize({
    startOnLoad: false,
    theme: "base",
    themeVariables: {
        primaryColor: "#fff7ed",
        primaryBorderColor: "#ea580c",
        primaryTextColor: "#2f241b",
        lineColor: "#9a3412",
        secondaryColor: "#ffedd5",
        tertiaryColor: "#fffaf2",
        fontFamily: "Courier New, monospace"
    },
    flowchart: {
        curve: "basis",
        useMaxWidth: true,
        htmlLabels: true
    }
});

const consultaInput = document.getElementById("consulta");
const analisarBtn = document.getElementById("analisarBtn");
const validacaoStatus = document.getElementById("validacaoStatus");
const listaErros = document.getElementById("listaErros");
const algebraInicial = document.getElementById("algebraInicial");
const algebraOtimizada = document.getElementById("algebraOtimizada");
const grafoContainer = document.getElementById("grafoContainer");
const planoExecucao = document.getElementById("planoExecucao");

analisarBtn.addEventListener("click", analisarConsulta);

async function analisarConsulta() {
    const consulta = consultaInput.value.trim();

    if (!consulta) {
        atualizarStatus("Digite uma consulta para analisar.", "invalid");
        mostrarErros(["A consulta não pode estar vazia."]);
        limparResultados();
        return;
    }

    analisarBtn.disabled = true;
    analisarBtn.textContent = "Analisando...";
    atualizarStatus("Processando consulta...", "neutral");
    mostrarErros([]);
    algebraInicial.textContent = "Gerando...";
    algebraOtimizada.textContent = "Gerando...";
    grafoContainer.textContent = "Gerando...";
    planoExecucao.innerHTML = "<li>Gerando...</li>";

    try {
        const response = await fetch("/consulta/analisar", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({ consulta })
        });

        const data = await response.json();

        if (!response.ok) {
            atualizarStatus("Consulta inválida.", "invalid");
            mostrarErros(data.erros || ["Não foi possível validar a consulta."]);
            limparResultados();
            return;
        }

        atualizarStatus("Consulta válida.", "valid");
        mostrarErros([]);
        algebraInicial.textContent = data.algebraInicial || "Nenhuma álgebra gerada.";
        algebraOtimizada.textContent = data.algebraOtimizada || "Nenhuma álgebra otimizada gerada.";
        await renderizarGrafo(data.grafo?.raiz || null);
        renderizarPlanoExecucao(data.grafo?.raiz || null);
    } catch (error) {
        atualizarStatus("Erro ao comunicar com o servidor.", "invalid");
        mostrarErros(["Não foi possível concluir a análise da consulta."]);
        limparResultados();
    } finally {
        analisarBtn.disabled = false;
        analisarBtn.textContent = "Analisar Consulta";
    }
}

function atualizarStatus(texto, tipo) {
    validacaoStatus.textContent = texto;
    validacaoStatus.className = `status ${tipo}`;
}

function mostrarErros(erros) {
    listaErros.innerHTML = "";

    if (!erros || erros.length === 0) {
        listaErros.classList.add("hidden");
        return;
    }

    erros.forEach((erro) => {
        const item = document.createElement("li");
        item.textContent = erro;
        listaErros.appendChild(item);
    });

    listaErros.classList.remove("hidden");
}

function limparResultados() {
    algebraInicial.textContent = "Nenhum resultado disponível.";
    algebraOtimizada.textContent = "Nenhum resultado disponível.";
    grafoContainer.textContent = "Nenhum grafo disponível.";
    planoExecucao.innerHTML = "<li>Nenhum plano disponível.</li>";
}

async function renderizarGrafo(raiz) {
    grafoContainer.innerHTML = "";

    if (!raiz) {
        grafoContainer.textContent = "Nenhum grafo disponível.";
        return;
    }

    const linhas = ["flowchart TD"];
    const contador = { valor: 0 };
    construirMermaid(raiz, linhas, contador);

    const definicao = linhas.join("\n");

    try {
        const { svg } = await mermaid.render(`grafico-${Date.now()}`, definicao);
        grafoContainer.innerHTML = svg;
    } catch (error) {
        const erro = document.createElement("p");
        erro.className = "mermaid-error";
        erro.textContent = "Não foi possível renderizar o grafo com Mermaid.";
        grafoContainer.appendChild(erro);
    }
}

function construirMermaid(no, linhas, contador) {
    const meuId = `n${contador.valor++}`;
    linhas.push(`${meuId}["${escaparLabelMermaid(no.valor)}"]`);

    if (no.esquerda) {
        const filhoEsquerdo = construirMermaid(no.esquerda, linhas, contador);
        linhas.push(`${meuId} --> ${filhoEsquerdo}`);
    }

    if (no.direita) {
        const filhoDireito = construirMermaid(no.direita, linhas, contador);
        linhas.push(`${meuId} --> ${filhoDireito}`);
    }

    return meuId;
}

function escaparLabelMermaid(texto) {
    return texto.replaceAll('"', "&quot;");
}

function renderizarPlanoExecucao(raiz) {
    planoExecucao.innerHTML = "";

    if (!raiz) {
        planoExecucao.innerHTML = "<li>Nenhum plano disponível.</li>";
        return;
    }

    const etapas = [];
    coletarPlanoPosOrdem(raiz, etapas);

    etapas.forEach((etapa) => {
        const item = document.createElement("li");
        item.textContent = etapa;
        planoExecucao.appendChild(item);
    });
}

function coletarPlanoPosOrdem(no, etapas) {
    if (!no) {
        return;
    }

    coletarPlanoPosOrdem(no.esquerda, etapas);
    coletarPlanoPosOrdem(no.direita, etapas);
    etapas.push(no.valor);
}
