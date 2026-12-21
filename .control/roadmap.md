<!-- acp-roadmap v1 -->
# Roadmap

Ahora: Cerrar F3 (validar la auditoría) y avanzar F4.5: motion, accesibilidad y barrido de adopción.
Siguiente: F4 · Nativo y pulido.
Actualizado: 2026-12-21

El detalle de cada fase manda en docs/roadmap/fase-*.md; este fichero es el resumen para el panel.

## F0 · Cimientos de datos — hecha
- [x] GameCatalog, caché con Room y modo degradado
- [x] Modelo library, logs y sessions con reglas de Firestore desplegadas
- [x] Foto de perfil sin Cloud Storage y persistencia offline

## F1 · El corazón del tracker — hecha
- [x] Estados, valoración, reseña, rejugadas y favorito (T1.1–T1.7)
- [x] Diario, sesiones, horas y duración HLTB (T1.8–T1.11)
- [x] Estadísticas, filtros y búsqueda en la biblioteca (T1.12–T1.15)

## F2 · Social — hecha
- [x] Username, perfil público, seguir y feed en vivo (T2.1–T2.4)
- [x] Top 4, listas, me gusta, reportar y bloquear (T2.5–T2.8)
- [x] Migración de amigos y alias de búsqueda (T2.9–T2.10)

## F3 · El «wow»: decidir y celebrar — en curso
- [x] Motor de recomendación y Home «Para ti» con acciones y aprendizaje (96ab27d)
- [x] Rewind: recap, pantalla, póster, compartir y aviso de fin de año (dbbedfa)
- [x] Tu historia con este juego (2fd1dfa)
- [x] Auditoría de cierre ejecutada (bbb353a)
- [ ] Auditoría validada por el propietario

## F4 · Nativo y pulido — pendiente
- [ ] Widget con Glance
- [ ] Ajustes de notificaciones y notificaciones sociales con FCM
- [ ] Notificación útil de backlog, nunca culpabilizante
- [ ] Modo offline afinado
- [ ] Estantería visual ordenable
- [ ] Tablet y plegable con lista-detalle
- [ ] Accesibilidad: contraste, tamaños táctiles y TalkBack
- [ ] Icono temático y pantalla de arranque
- [ ] Home de descubrimiento: rail de trending y grid de pósters
- [ ] Rutas tipadas y hiltViewModel por destino
- [ ] Paginación del catálogo con Paging 3

## F4.5 · Diseño, animaciones y auditoría de experiencia — en curso
- [x] Re-anclaje al design system nuevo (DX-T23–T27)
- [x] Inventario de pantallas y revisión contra DESIGN.md (DX-T1–T3)
- [x] Biblioteca por grupos y skeletons en toda la app (f31771f)
- [ ] Priorizar hallazgos y cerrar los bloqueantes (DX-T4)
- [ ] Sistema de motion: transiciones, microinteracciones y celebraciones (DX-T5–T10)
- [ ] Auditoría funcional: vistas, acciones huérfanas y navegación (DX-T11–T14)
- [ ] Estados vacío, carga, error y offline, copy y densidades (DX-T15–T17)
- [ ] Contraste, TalkBack, tablet y plegable (DX-T18–T20)
- [ ] Informe firmado y DESIGN.md con el motion (DX-T21–T22)
