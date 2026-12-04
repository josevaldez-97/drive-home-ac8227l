# Verificación local del prototipo 0.5

- [x] 14 HOME: sin duplicados de accesos, velocímetro ni reproductor; sin desborde vertical en configuración inicial
- [x] 14 editores: agregar 2 widgets, reflejar HOME, restaurar; carrusel G/N funcional
- [x] Accesos independientes, altas/bajas por carátula
- [x] Selector contextual, radio anterior/siguiente/silencio y controles deshabilitados sin simulación
- [x] Video Center: dos distribuciones y retorno
- [x] Fondos individuales, globales e importación de imagen propia
- [x] Viajes: dos días independientes, agregación de dos trayectos en el mismo día y odómetro estimado
- [x] Combustible: lleno/parcial/lleno, 100 km/10 L=10 km/L, 700 Gs/km, autonomía estimada
- [x] Mantenimiento: crear, calcular km restantes y marcar realizado
- [x] Relectura del almacenamiento simulado: conserva viajes, combustible, servicio, fondo y accesos
- [x] Exportación real JSON contiene registros nuevos
- [x] Importación de respaldo JSON recupera registros y preferencias
- [x] Sin excepciones JavaScript

Chromium mediante HTML cargado en memoria, imágenes de referencia incrustadas para pruebas y almacenamiento simulado. El entorno bloqueó file:// y navegación HTTP local, por lo que no certifica persistencia real al reiniciar Chrome/Edge ni prueba Android.
