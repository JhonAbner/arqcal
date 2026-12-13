const API = '/api';
let projetoSelecionadoId = null;

function parseNum(valor) {
    if (valor === null || valor === undefined) return null;
    const limpo = String(valor).trim().replace(',', '.');
    if (limpo === '') return null;
    const n = Number(limpo);
    return Number.isNaN(n) ? NaN : n;
}

function mostrarMensagem(texto, erro = false) {
    const el = document.getElementById('banner');
    el.textContent = texto;
    el.className = 'banner ' + (erro ? 'err' : 'ok');
    setTimeout(() => {
        el.className = 'banner';
    }, 4500);
}

async function apiFetch(url, options = {}) {
    const resp = await fetch(API + url, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    if (!resp.ok) {
        let msg = `Erro HTTP ${resp.status}`;
        try {
            const data = await resp.json();
            msg = data.mensagem || data.message || data.error || JSON.stringify(data);
        } catch (_) { }
        throw new Error(msg);
    }
    if (resp.status === 204) return null;
    return resp.json();
}

function fmtNum(v) {
    if (v === null || v === undefined) return '0.00';
    const n = Number(v);
    return Number.isNaN(n) ? String(v) : n.toFixed(2);
}

async function carregarProjetos() {
    try {
        const busca = document.getElementById('filtro-busca').value.trim();
        const query = busca ? `?busca=${encodeURIComponent(busca)}` : '';
        const projetos = await apiFetch('/projetos' + query);
        const container = document.getElementById('lista-projetos');

        if (!projetos || projetos.length === 0) {
            container.innerHTML = '<p class="empty">Nenhum projeto encontrado.</p>';
            return;
        }

        container.innerHTML = projetos.map(p => `
      <div class="projeto-item ${p.id === projetoSelecionadoId ? 'active' : ''}" onclick="selecionarProjeto(${p.id})">
        <div>
          <strong>${p.nome ?? 'Projeto #' + p.id}</strong>
          <small>${p.cliente ?? ''} ${p.status ? '• ' + p.status : ''}</small>
        </div>
        <button class="btn-danger" onclick="event.stopPropagation(); excluirProjeto(${p.id})">Excluir</button>
      </div>
    `).join('');
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function criarProjeto(event) {
    event.preventDefault();
    try {
        const body = {
            nome: document.getElementById('proj-nome').value.trim(),
            cliente: document.getElementById('proj-cliente').value.trim(),
            status: document.getElementById('proj-status').value
        };
        const criado = await apiFetch('/projetos', {
            method: 'POST',
            body: JSON.stringify(body)
        });
        event.target.reset();
        mostrarMensagem('Projeto criado com sucesso.');
        projetoSelecionadoId = criado.id;
        await carregarProjetos();
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

// [ADICIONADO AQUI] Função para editar nome, cliente e status do projeto selecionado
async function atualizarProjeto(event, id) {
    event.preventDefault();
    try {
        const body = {
            nome: document.getElementById('edit-proj-nome').value.trim(),
            cliente: document.getElementById('edit-proj-cliente').value.trim(),
            status: document.getElementById('edit-proj-status').value
        };
        await apiFetch(`/projetos/${id}`, {
            method: 'PUT',
            body: JSON.stringify(body)
        });
        mostrarMensagem('Projeto atualizado com sucesso.');
        await carregarProjetos();
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function excluirProjeto(id) {
    if (!confirm('Desejas mesmo excluir este projeto?')) return;
    try {
        await apiFetch(`/projetos/${id}`, { method: 'DELETE' });
        if (projetoSelecionadoId === id) {
            projetoSelecionadoId = null;
            document.getElementById('detalhe-area').innerHTML =
                '<div class="card"><p class="empty">Projeto removido. Seleciona outro projeto.</p></div>';
        }
        mostrarMensagem('Projeto excluído.');
        await carregarProjetos();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function selecionarProjeto(id) {
    projetoSelecionadoId = id;
    await carregarProjetos();
    await renderizarDetalheProjeto();
}

async function renderizarDetalheProjeto() {
    if (!projetoSelecionadoId) return;
    const area = document.getElementById('detalhe-area');

    try {
        const projeto = await apiFetch(`/projetos/${projetoSelecionadoId}`);

        let terreno = null;
        try {
            terreno = await apiFetch(`/projetos/${projetoSelecionadoId}/terreno`);
        } catch (_) { }

        let calculos = null;
        try {
            calculos = await apiFetch(`/projetos/${projetoSelecionadoId}/calculos`);
        } catch (_) { }

        let edificacoes = [];
        try {
            edificacoes = await apiFetch(`/projetos/${projetoSelecionadoId}/edificacoes`);
        } catch (_) { }

        const pavimentosPorEdif = {};
        for (const ed of edificacoes) {
            try {
                pavimentosPorEdif[ed.id] = await apiFetch(`/edificacoes/${ed.id}/pavimentos`);
            } catch (_) {
                pavimentosPorEdif[ed.id] = [];
            }
        }

        area.innerHTML = `
      <div class="card">
        <h2>Projeto: ${projeto.nome ?? ''} (#${projeto.id})</h2>
        <p style="color: var(--muted); font-size: 0.9rem;">
          Cliente: <strong>${projeto.cliente ?? '-'}</strong> • Estado: <strong>${projeto.status ?? '-'}</strong>
        </p>

        <!-- [ADICIONADO AQUI] Formulário para editar os dados do projeto -->
        <form onsubmit="atualizarProjeto(event, ${projeto.id})" style="margin-top: 14px; padding-top: 14px; border-top: 1px solid var(--border);">
          <h3 style="font-size: 0.95rem; margin-bottom: 10px;">Editar Dados do Projeto</h3>
          <div class="row">
            <div>
              <label for="edit-proj-nome">Nome do projeto *</label>
              <input id="edit-proj-nome" type="text" required value="${projeto.nome ?? ''}" />
            </div>
            <div>
              <label for="edit-proj-cliente">Cliente *</label>
              <input id="edit-proj-cliente" type="text" required value="${projeto.cliente ?? ''}" />
            </div>
            <div>
              <label for="edit-proj-status">Estado</label>
              <select id="edit-proj-status">
                <option value="EM_ANALISE" ${projeto.status === 'EM_ANALISE' ? 'selected' : ''}>EM_ANALISE</option>
                <option value="APROVADO" ${projeto.status === 'APROVADO' ? 'selected' : ''}>APROVADO</option>
                <option value="REVISAO" ${projeto.status === 'REVISAO' ? 'selected' : ''}>REVISAO</option>
              </select>
            </div>
          </div>
          <div class="btn-group">
            <button type="submit" class="btn-primary">Salvar Alterações</button>
          </div>
        </form>

        <h3 style="margin-top: 16px; font-size: 1rem;">Índices Urbanísticos</h3>
        ${calculos ? `
          <div class="indices-grid">
            <div class="indice-box"><span>Área Terreno (m²)</span><strong>${fmtNum(calculos.areaTerreno)}</strong></div>
            <div class="indice-box"><span>Área Permeável (m²)</span><strong>${fmtNum(calculos.areaPermeavel)}</strong></div>
            <div class="indice-box"><span>Projeção Total (m²)</span><strong>${fmtNum(calculos.areaProjecaoTotal)}</strong></div>
            <div class="indice-box"><span>Construída Total (m²)</span><strong>${fmtNum(calculos.areaConstruidaTotal)}</strong></div>
            <div class="indice-box"><span>Área Computável (m²)</span><strong>${fmtNum(calculos.areaComputavel)}</strong></div>
            <div class="indice-box"><span>Taxa Ocupação — TO (%)</span><strong>${fmtNum(calculos.taxaOcupacao)}%</strong></div>
            <div class="indice-box"><span>Taxa Permeabilidade — TP (%)</span><strong>${fmtNum(calculos.taxaPermeabilidade)}%</strong></div>
            <div class="indice-box"><span>Coef. Aproveitamento — CA</span><strong>${fmtNum(calculos.coeficienteAproveitamento)}</strong></div>
          </div>
        ` : '<p class="empty">Sem cálculos disponíveis ainda.</p>'}
      </div>

      <div class="card">
        <h2>Terreno</h2>
        <form onsubmit="salvarTerreno(event)">
          <div class="row">
            <div>
              <label for="terr-largura">Largura (m) *</label>
              <input id="terr-largura" type="text" inputmode="decimal" required value="${terreno?.largura ?? ''}" />
            </div>
            <div>
              <label for="terr-comprimento">Comprimento (m) *</label>
              <input id="terr-comprimento" type="text" inputmode="decimal" required value="${terreno?.comprimento ?? ''}" />
            </div>
            <div>
              <label for="terr-area">Área Total (m²)</label>
              <input id="terr-area" type="text" inputmode="decimal" value="${terreno?.areaTotal ?? ''}" />
            </div>
            <div>
              <label for="terr-perm">Área Permeável (m²) *</label>
              <input id="terr-perm" type="text" inputmode="decimal" required value="${terreno?.areaPermeavel ?? ''}" />
            </div>
          </div>
          <div class="btn-group">
            <button type="submit" class="btn-primary">Guardar Terreno</button>
            ${terreno ? '<button type="button" class="btn-danger" onclick="excluirTerreno()">Remover Terreno</button>' : ''}
          </div>
        </form>
      </div>

      <div class="card">
        <h2>Edificações</h2>
        <form onsubmit="criarEdificacao(event)">
          <div class="row">
            <div>
              <label for="edif-nome">Nome / Bloco *</label>
              <input id="edif-nome" type="text" required placeholder="Ex.: Bloco A" />
            </div>
            <div>
              <label for="edif-projecao">Área de Projeção (m²) *</label>
              <input id="edif-projecao" type="text" inputmode="decimal" required placeholder="Ex.: 120,00" />
            </div>
            <div>
              <label for="edif-pavimentos">Qtd. de Pavimentos *</label>
              <input id="edif-pavimentos" type="number" min="0" step="1" required placeholder="Ex.: 2" />
            </div>
          </div>
          <div class="btn-group">
            <button type="submit" class="btn-primary">Adicionar Edificação</button>
          </div>
        </form>

        ${edificacoes.length === 0 ? '<p class="empty">Nenhuma edificação cadastrada.</p>' : edificacoes.map(ed => {
            const pavs = pavimentosPorEdif[ed.id] || [];
            return `
            <div style="margin-top: 16px; padding-top: 14px; border-top: 1px solid var(--border);">
              <div style="display:flex; justify-content:space-between; align-items:center; gap:8px; flex-wrap:wrap;">
                <div>
                  <strong>${ed.nome ?? 'Edificação #' + ed.id}</strong>
                  <small style="color: var(--muted); display:block;">
                    Projeção: ${fmtNum(ed.areaProjecao)} m²
                    ${ed.quantidadePavimentos !== undefined && ed.quantidadePavimentos !== null ? ` • Pavimentos previstos: ${ed.quantidadePavimentos}` : ''}
                  </small>
                </div>
                <button class="btn-danger" onclick="excluirEdificacao(${ed.id})">Excluir Edificação</button>
              </div>

              <form onsubmit="criarPavimento(event, ${ed.id})" style="margin-top: 10px;">
                <div class="row">
                  <div>
                    <label>Descrição do Pavimento *</label>
                    <input id="pav-desc-${ed.id}" type="text" required placeholder="Ex.: Térreo" />
                  </div>
                  <div>
                    <label>Área Construída (m²) *</label>
                    <input id="pav-area-${ed.id}" type="text" inputmode="decimal" required placeholder="Ex.: 110,00" />
                  </div>
                  <div style="display:flex; align-items:flex-end;">
                    <button type="submit" class="btn-secondary" style="width:100%;">+ Pavimento</button>
                  </div>
                </div>
              </form>

              ${pavs.length ? `
                <table>
                  <thead>
                    <tr>
                      <th>Pavimento</th>
                      <th>Área Construída (m²)</th>
                      <th>Ação</th>
                    </tr>
                  </thead>
                  <tbody>
                    ${pavs.map(pv => `
                      <tr>
                        <td>${pv.descricao ?? pv.nome ?? 'Pavimento #' + pv.id}</td>
                        <td>${fmtNum(pv.areaConstruida)}</td>
                        <td><button class="btn-danger" onclick="excluirPavimento(${pv.id})">Remover</button></td>
                      </tr>
                    `).join('')}
                  </tbody>
                </table>
              ` : '<p class="empty">Sem pavimentos nesta edificação.</p>'}
            </div>
          `;
        }).join('')}
      </div>
    `;
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function salvarTerreno(event) {
    event.preventDefault();
    try {
        const body = {
            largura: parseNum(document.getElementById('terr-largura').value),
            comprimento: parseNum(document.getElementById('terr-comprimento').value),
            areaTotal: parseNum(document.getElementById('terr-area').value),
            areaPermeavel: parseNum(document.getElementById('terr-perm').value)
        };
        await apiFetch(`/projetos/${projetoSelecionadoId}/terreno`, {
            method: 'POST',
            body: JSON.stringify(body)
        });
        mostrarMensagem('Terreno guardado e índices recalculados.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function excluirTerreno() {
    try {
        await apiFetch(`/projetos/${projetoSelecionadoId}/terreno`, { method: 'DELETE' });
        mostrarMensagem('Terreno removido.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function criarEdificacao(event) {
    event.preventDefault();
    try {
        const body = {
            nome: document.getElementById('edif-nome').value.trim(),
            areaProjecao: parseNum(document.getElementById('edif-projecao').value),
            quantidadePavimentos: parseInt(document.getElementById('edif-pavimentos').value, 10)
        };
        await apiFetch(`/projetos/${projetoSelecionadoId}/edificacoes`, {
            method: 'POST',
            body: JSON.stringify(body)
        });
        event.target.reset();
        mostrarMensagem('Edificação adicionada.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function excluirEdificacao(id) {
    try {
        await apiFetch(`/edificacoes/${id}`, { method: 'DELETE' });
        mostrarMensagem('Edificação removida.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function criarPavimento(event, edificacaoId) {
    event.preventDefault();
    try {
        const descInput = document.getElementById(`pav-desc-${edificacaoId}`);
        const areaInput = document.getElementById(`pav-area-${edificacaoId}`);
        const body = {
            nome: descInput.value.trim(),
            areaConstruida: parseNum(areaInput.value)
        };
        await apiFetch(`/edificacoes/${edificacaoId}/pavimentos`, {
            method: 'POST',
            body: JSON.stringify(body)
        });
        descInput.value = '';
        areaInput.value = '';
        mostrarMensagem('Pavimento adicionado.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

async function excluirPavimento(id) {
    try {
        await apiFetch(`/pavimentos/${id}`, { method: 'DELETE' });
        mostrarMensagem('Pavimento removido.');
        await renderizarDetalheProjeto();
    } catch (e) {
        mostrarMensagem(e.message, true);
    }
}

carregarProjetos();