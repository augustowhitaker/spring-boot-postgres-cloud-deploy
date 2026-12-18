const PRECO_UNITARIO = 5.00;
const PIX_CHAVE = "";
const WHATSAPP_NUMERO = "";
let numerosSelecionados = [];

document.addEventListener('DOMContentLoaded', async () => {
  carregarGrade();
  await carregarNumeros();
  verificarGanhador();
});

async function carregarNumeros() {
  const res = await fetch(`/api/numeros?rifa_id=${RIFA_ID}`);
  const numeros = await res.json();

  numeros.forEach(n => {
    if (n.status !== 'disponivel') {
      const el = document.querySelector(`.numero[data-numero="${n.id}"]`);
      if (el) el.classList.add('bloqueado');
    }
  });
}

function carregarGrade() {
  const grid = document.getElementById('grid-numeros');
  grid.innerHTML = '';

  for (let i = 1; i <= 50; i++) {
    const div = document.createElement('div');
    div.classList.add('numero');
    div.innerText = i.toString().padStart(2, '0');
    div.dataset.numero = i;
    div.addEventListener('click', () => toggleNumero(div, i));
    grid.appendChild(div);
  }
}

function toggleNumero(el, n) {
  if (el.classList.contains('bloqueado')) return;

  if (numerosSelecionados.includes(n)) {
    numerosSelecionados = numerosSelecionados.filter(x => x !== n);
    el.classList.remove('selecionado');
  } else {
    numerosSelecionados.push(n);
    el.classList.add('selecionado');
  }

  const total = numerosSelecionados.length * PRECO_UNITARIO;

  document.getElementById('resumo-selecao').innerText =
    numerosSelecionados.length === 0
      ? 'Nenhum número selecionado'
      : `Selecionados: ${numerosSelecionados.sort((a, b) => a - b).join(', ')}`;

  const vTotal = document.getElementById('valor-total');
  if (vTotal) vTotal.innerText = `R$ ${total.toFixed(2).replace('.', ',')}`;
}

async function finalizarReserva() {
  const nome = document.getElementById('nome').value.trim();
  const whatsapp = document.getElementById('whatsapp').value.trim();

  if (!numerosSelecionados.length || !nome || !whatsapp)
    return alert('Preencha os dados e escolha os números!');

  const res = await fetch('/api/reservar', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ rifa_id: RIFA_ID, numeros: numerosSelecionados, nome, whatsapp })
  });

  if (res.ok) {
    document.getElementById('checkout-pix').classList.remove('hidden');
    document.getElementById('checkout-pix').scrollIntoView({ behavior: 'smooth' });
  } else {
    const data = await res.json();
    alert(data.erro || 'Erro na reserva.');
    location.reload();
  }
}

function copiarChavePix() {
  if (!PIX_CHAVE) return alert('Chave PIX ainda não configurada.');
  const dummy = document.createElement("input");
  document.body.appendChild(dummy);
  dummy.value = PIX_CHAVE;
  dummy.select();
  document.execCommand("copy");
  document.body.removeChild(dummy);
  alert('Chave PIX Copiada!');
}

function enviarWhatsApp() {
  if (!WHATSAPP_NUMERO) return alert('WhatsApp ainda não configurado.');
  const nome = document.getElementById('nome').value.trim();
  const nrs = numerosSelecionados.sort((a, b) => a - b).join(', ');
  const total = (numerosSelecionados.length * 5).toFixed(2).replace('.', ',');

  const mensagem =
    `Olá! Sou ${nome}. Escolhi os números: ${nrs} (${RIFA_NOME}). Total: R$ ${total}. Fiz minha reserva. Aguardo confirmação.`;

  const url =
    `https://api.whatsapp.com/send?phone=${WHATSAPP_NUMERO}&text=${encodeURIComponent(mensagem)}`;

  window.open(url, '_blank');

  setTimeout(() => {
    alert('Sua reserva foi enviada! Aguarde a confirmação.');
    location.reload();
  }, 1500);
}

async function verificarGanhador() {
  try {
    const res = await fetch(`/api/ganhador?rifa_id=${RIFA_ID}`);
    const g = await res.json();

    if (g && g.id && (g.rifa_id === undefined || g.rifa_id === RIFA_ID)) {
      document.getElementById('banner-ganhador').classList.remove('hidden');
      document.getElementById('vencedor-num').textContent = String(g.id).padStart(2, '0');
      document.getElementById('vencedor-nome').textContent = g.nome;
      document.getElementById('resumo-selecao').textContent = '';

      const secao = document.querySelector('.secao-numeros');
      if (secao) secao.style.display = 'none';
      const cad = document.querySelector('.area-cadastro');
      if (cad) cad.style.display = 'none';
      const btn = document.querySelector('.btn-comprar');
      if (btn) btn.style.display = 'none';
    }
  } catch (e) {
    // Silencioso
  }
}
