const consultaInput = document.getElementById("consulta");
const analisarBtn = document.getElementById("analisarBtn");
const validacaoStatus = document.getElementById("validacaoStatus");
const listaErros = document.getElementById("listaErros");
const algebraInicial = document.getElementById("algebraInicial");
const algebraOtimizada = document.getElementById("algebraOtimizada");
const grafoContainer = document.getElementById("grafoContainer");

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
        renderizarGrafo(data.grafo?.raiz || null);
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
}

function renderizarGrafo(raiz) {
    grafoContainer.innerHTML = "";

    if (!raiz) {
        grafoContainer.textContent = "Nenhum grafo disponível.";
        return;
    }

    const arvore = document.createElement("ul");
    arvore.className = "tree-list";
    arvore.appendChild(criarNoArvore(raiz));
    grafoContainer.appendChild(arvore);
}

function criarNoArvore(no) {
    const item = document.createElement("li");
    item.className = "tree-node";

    const label = document.createElement("span");
    label.className = "tree-label";
    label.textContent = no.valor;
    item.appendChild(label);

    const filhos = [];
    if (no.esquerda) {
        filhos.push(no.esquerda);
    }
    if (no.direita) {
        filhos.push(no.direita);
    }

    if (filhos.length > 0) {
        const listaFilhos = document.createElement("ul");
        listaFilhos.className = "tree-list";

        filhos.forEach((filho) => {
            listaFilhos.appendChild(criarNoArvore(filho));
        });

        item.appendChild(listaFilhos);
    }

    return item;
}
