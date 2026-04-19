const CACHE_NAME = 'salon-app-cache-v1';
// Esta lista incluye los archivos principales necesarios para que la aplicación se ejecute.
const urlsToCache = [
  '/',
  '/index.html',
  'https://cdn.tailwindcss.com'
];

// Evento 'install': se dispara cuando el navegador instala el service worker.
self.addEventListener('install', event => {
  // Le decimos al navegador que espere hasta que nuestra promesa se resuelva.
  event.waitUntil(
    // Abrimos un caché por su nombre.
    caches.open(CACHE_NAME)
      .then(cache => {
        console.log('Cache abierto');
        // Agregamos todas nuestras URLs especificadas al caché.
        return cache.addAll(urlsToCache);
      })
  );
});

// Evento 'activate': se dispara cuando el service worker se activa.
// Este es un buen lugar para limpiar cachés antiguos.
self.addEventListener('activate', event => {
  const cacheWhitelist = [CACHE_NAME];
  event.waitUntil(
    caches.keys().then(cacheNames => {
      return Promise.all(
        cacheNames.map(cacheName => {
          if (cacheWhitelist.indexOf(cacheName) === -1) {
            // Si el nombre del caché no está en nuestra lista blanca, lo eliminamos.
            return caches.delete(cacheName);
          }
        })
      );
    })
  );
});

// Evento 'fetch': se dispara para cada solicitud de red.
self.addEventListener('fetch', event => {
  event.respondWith(
    // Primero, buscamos una respuesta en el caché.
    caches.match(event.request)
      .then(response => {
        // Si encontramos una respuesta en el caché, la retornamos.
        if (response) {
          return response;
        }

        // Si no, la solicitamos a la red.
        return fetch(event.request).then(
          networkResponse => {
            // Para esta configuración simple, solo la retornamos.
            // Esta es una estrategia de "Caché con fallback a la red".
            return networkResponse;
          }
        );
      })
      .catch(error => {
        // Este es un fallback offline muy básico.
        console.log('La solicitud de red falló; sirviendo desde caché si es posible.', error);
      })
  );
});
