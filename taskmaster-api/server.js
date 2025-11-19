const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Rutas
app.use('/api/auth', require('./routes/auth'));
app.use('/api/tasks', require('./routes/tasks'));
app.use('/api/notes', require('./routes/notes'));

// Ruta de prueba
app.get('/', (req, res) => {
  res.json({
    message: '🚀 TaskMaster API funcionando correctamente',
    endpoints: {
      'POST /api/auth/register': 'Registrar nuevo usuario',
      'POST /api/auth/login': 'Iniciar sesión',
      'GET /api/tasks': 'Obtener todas las tareas',
      'POST /api/tasks': 'Crear nueva tarea',
      'GET /api/notes': 'Obtener todas las notas',
      'POST /api/notes': 'Crear nueva nota'
    }
  });
});

// Iniciar servidor
app.listen(PORT, '0.0.0.0', () => {
  console.log(`🎯 Servidor corriendo en http://localhost:${PORT}`);
  console.log(`📱 Listo para conexiones desde Android Studio`);
});