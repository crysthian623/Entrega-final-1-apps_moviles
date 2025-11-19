const express = require('express');
const fs = require('fs');
const path = require('path');
const { v4: uuidv4 } = require('uuid');

const router = express.Router();

// Ruta al archivo de tareas
const tasksFilePath = path.join(__dirname, '../data/tasks.json');

// Helper para leer tareas
const readTasks = () => {
  try {
    const data = fs.readFileSync(tasksFilePath, 'utf8');
    return JSON.parse(data);
  } catch (error) {
    return [];
  }
};

// Helper para guardar tareas
const saveTasks = (tasks) => {
  fs.writeFileSync(tasksFilePath, JSON.stringify(tasks, null, 2));
};

// OBTENER tareas del usuario autenticado
router.get('/', (req, res) => {
  try {
    const { userId } = req.query;
    
    // Validar que se proporcione userId
    if (!userId) {
      return res.status(400).json({
        success: false,
        message: 'userId es requerido'
      });
    }
    
    const tasks = readTasks();
    // Filtrar tareas solo del usuario autenticado
    const userTasks = tasks.filter(task => task.userId === userId);
    
    res.json({
      success: true,
      count: userTasks.length,
      data: userTasks
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al obtener tareas'
    });
  }
});

// CREAR nueva tarea
router.post('/', (req, res) => {
  try {
    const { title, description, dueDate, priority, userId } = req.body;

    // Validaciones
    if (!title || !userId) {
      return res.status(400).json({
        success: false,
        message: 'Título y userId son requeridos'
      });
    }

    const tasks = readTasks();

    // Crear nueva tarea
    const newTask = {
      id: uuidv4(),
      title,
      description: description || '',
      dueDate: dueDate || '',
      priority: priority || 'MEDIUM',
      completed: false,
      createdAt: new Date().toISOString(),
      userId
    };

    tasks.push(newTask);
    saveTasks(tasks);

    res.status(201).json({
      success: true,
      message: 'Tarea creada exitosamente',
      data: newTask
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al crear tarea'
    });
  }
});

// ACTUALIZAR tarea
router.put('/:id', (req, res) => {
  try {
    const { id } = req.params;
    const updates = req.body;
    const { userId } = req.body; // userId debe venir en el body

    if (!userId) {
      return res.status(400).json({
        success: false,
        message: 'userId es requerido'
      });
    }

    const tasks = readTasks();
    const taskIndex = tasks.findIndex(task => task.id === id);

    if (taskIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Tarea no encontrada'
      });
    }

    // Verificar que la tarea pertenezca al usuario
    if (tasks[taskIndex].userId !== userId) {
      return res.status(403).json({
        success: false,
        message: 'No tienes permiso para actualizar esta tarea'
      });
    }

    // Actualizar tarea (mantener userId original)
    tasks[taskIndex] = { ...tasks[taskIndex], ...updates, userId: tasks[taskIndex].userId };
    saveTasks(tasks);

    res.json({
      success: true,
      message: 'Tarea actualizada exitosamente',
      data: tasks[taskIndex]
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al actualizar tarea'
    });
  }
});

// ELIMINAR tarea
router.delete('/:id', (req, res) => {
  try {
    const { id } = req.params;
    const { userId } = req.query; // userId viene como query parameter

    if (!userId) {
      return res.status(400).json({
        success: false,
        message: 'userId es requerido'
      });
    }

    const tasks = readTasks();
    const taskIndex = tasks.findIndex(task => task.id === id);

    if (taskIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Tarea no encontrada'
      });
    }

    // Verificar que la tarea pertenezca al usuario
    if (tasks[taskIndex].userId !== userId) {
      return res.status(403).json({
        success: false,
        message: 'No tienes permiso para eliminar esta tarea'
      });
    }

    // Eliminar tarea
    tasks.splice(taskIndex, 1);
    saveTasks(tasks);

    res.json({
      success: true,
      message: 'Tarea eliminada exitosamente'
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al eliminar tarea'
    });
  }
});

module.exports = router;