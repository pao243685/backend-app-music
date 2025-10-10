import { API_BASE_URL } from "./api.js";

const detailContent = document.getElementById('detalle-content');
const artImagen = document.getElementById('art-imagen');

const params = new URLSearchParams(window.location.search);
const artId = params.get('id');

async function fetchArtDetail(id) {
  
  try{
    const res = await fetch(`${API_BASE_URL}/${id}`);
    const data = await res.json();
    const art = data.data;

    const imgUrl = art.image_id ? `https://www.artic.edu/iiif/2/${art.image_id}/full/843,/0/default.jpg` : '';

    artImagen.src = imgUrl;
    artImagen.alt = art.title;

    detailContent.innerHTML = `
      <h2>${art.title}</h2>
      <p><strong>Artista:</strong> ${art.artist_title || "Desconocido"}</p>
      <p><strong>Clasificación:</strong> ${art.classification_title || "—"}</p>
      <p><strong>Medio:</strong> ${art.medium_display || "—"}</p>
      <p><strong>Fecha:</strong> ${art.date_display || "—"}</p>
      <a href="https://www.artic.edu/artworks/${art.id}" target="_blank">Ver en Art Institute of Chicago</a>
    `;

  } catch(err){
    detailContent.innerHTML = `<p style="color:red;">Error al cargar la obra: ${err.message}</p>`;
  }
}

fetchArtDetail(artId);
