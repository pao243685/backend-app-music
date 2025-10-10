import { API_BASE_URL } from "./api.js";

const modal = document.getElementById('search-modal');
const openBtn = document.getElementById('search-open');
const closeBtn = document.getElementById('close-modal');
const searchBtn = document.getElementById('search-btn');
const resultsGallery = document.getElementById('search-results');
const destacSection = document.getElementById('destac-gallery');

openBtn.addEventListener('click', () => modal.style.display = 'flex');
closeBtn.addEventListener('click', () => modal.style.display = 'none');

async function searchArt({ query = '', technique = '' } = {}) {
  destacSection.innerHTML = ''; 

  const url = `${API_BASE_URL}/search?limit=12&fields=id,title,image_id,artist_title&q=${query || ''}${technique ? ` classification_title=${technique}` : ''} image_id:*`;
  try {
    const res = await fetch(url);
    const data = await res.json();

    resultsGallery.innerHTML = '';
    data.data.forEach(art => {
      if (!art.image_id) return;
      const imgUrl = `https://www.artic.edu/iiif/2/${art.image_id}/full/400,/0/default.jpg`;
      const card = document.createElement('div');
      card.className = 'obra';
      card.innerHTML = `
        <img src="${imgUrl}" alt="${art.title}">
        <h3 class="titulo">${art.title}</h3>
        <p class="artista">${art.artist_title || "Desconocido"}</p>
      `;
      card.addEventListener('click', () => {
        window.location.href = `descripcion.html?id=${art.id}`;
      });
      resultsGallery.appendChild(card);
    });
    modal.style.display = 'none';
  } catch (err) {
    resultsGallery.innerHTML = `<p>Error: ${err.message}</p>`;
  }
}

searchBtn.addEventListener('click', () => {
  const q = document.getElementById('q').value.trim();
  if (q) {
    searchArt({ query: q });
  } else {
    searchArt();
  }
});

document.getElementById('search-paintings')
  .addEventListener('click', () => searchArt({ technique: 'Painting' }));
document.getElementById('search-sculptures')
  .addEventListener('click', () => searchArt({ technique: 'Sculpture' }));
document.getElementById('search-prints')
  .addEventListener('click', () => searchArt({ technique: 'Textile' }));
document.getElementById('search-drawings')
  .addEventListener('click', () => searchArt({ technique: 'Drawing' }));
document.getElementById('search-photography')
  .addEventListener('click', () => searchArt({ technique: 'Photograph' }));
