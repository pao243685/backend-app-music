import { API_BASE_URL } from "./api.js";

const Gallery = document.getElementById('destac-gallery');

async function destacados() {
  
  try {
    const res = await fetch(`${API_BASE_URL}?limit=12&fields=id,title,image_id,artist_title`);
    const data = await res.json();
    Gallery.innerHTML = '';
    data.data.forEach(art => {
      if(!art.image_id) return;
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
      Gallery.appendChild(card);
    });
  } catch(err){
    Gallery.innerHTML = `<p>Error: ${err.message}</p>`;
  }
}
destacados();
