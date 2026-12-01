let chartOcupacao = null;

function obterToken() {
    return localStorage.getItem("token") || sessionStorage.getItem("token") || "";
}

async function carregarIndicadores() {
    const inicio = document.getElementById("filtroInicio").value;
    const fim = document.getElementById("filtroFim").value;
    const params = new URLSearchParams();
    if (inicio) params.append("inicio", inicio);
    if (fim) params.append("fim", fim);

    const resp = await fetch("/relatorios/indicadores?" + params.toString(), {
        headers: { "Authorization": "Bearer " + obterToken() }
    });
    if (!resp.ok) return;
    const dados = await resp.json();

    document.getElementById("totalReservas").textContent = dados.totalReservas;
    document.getElementById("totalAprovadas").textContent = dados.totalAprovadas;
    document.getElementById("totalRejeitadas").textContent = dados.totalRejeitadas;
    document.getElementById("totalParticipantes").textContent = dados.totalParticipantesPrevistos;

    const listaEspacos = document.getElementById("listaEspacos");
    listaEspacos.innerHTML = (dados.espacosMaisUtilizados || [])
        .map(e => `<li>${e.espaco} — ${e.totalReservas} reservas (${e.totalParticipantes} participantes)</li>`)
        .join("");

    const listaCategorias = document.getElementById("listaCategorias");
    listaCategorias.innerHTML = (dados.categoriasMaisUtilizadas || [])
        .map(c => `<li>${c.categoria} — ${c.totalReservas} reservas</li>`)
        .join("");

    renderizarGrafico(dados.ocupacaoUltimos6Meses || []);
}

function renderizarGrafico(serie) {
    const ctx = document.getElementById("graficoOcupacao").getContext("2d");
    if (chartOcupacao) chartOcupacao.destroy();

    chartOcupacao = new Chart(ctx, {
        type: "bar",
        data: {
            labels: serie.map(p => p.mes),
            datasets: [
                { label: "Reservas", data: serie.map(p => p.reservas), backgroundColor: "#2e7d32" },
                { label: "Participantes", data: serie.map(p => p.participantes), backgroundColor: "#1565c0" }
            ]
        }
    });
}

async function gerarRelatorio() {
    const inicio = document.getElementById("filtroInicio").value;
    const fim = document.getElementById("filtroFim").value;
    const params = new URLSearchParams();
    if (inicio) params.append("inicio", inicio);
    if (fim) params.append("fim", fim);

    const resp = await fetch("/relatorios/gerar?" + params.toString(), {
        method: "POST",
        headers: { "Authorization": "Bearer " + obterToken() }
    });
    if (resp.ok) {
        alert("Relatório gerado e armazenado com sucesso!");
    } else {
        alert("Erro ao gerar relatório.");
    }
}

document.getElementById("btnFiltrar").addEventListener("click", carregarIndicadores);
document.getElementById("btnGerarRelatorio").addEventListener("click", gerarRelatorio);
document.addEventListener("DOMContentLoaded", carregarIndicadores);
