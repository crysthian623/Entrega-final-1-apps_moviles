const express = require('express');
const fs = require('fs');
const path = require('path');
const { v4: uuidv4 } = require('uuid');

const router = express.Router();

// Ruta al archivo de notas
const notesFilePath = path.join(__dirname, '../data/notes.json');

// Helper para leer notas
const readNotes = () => {
  try {
    const data = fs.readFileSync(notesFilePath, 'utf8');
    return JSON.parse(data);
  } catch (error) {
    return [];
  }
};

// Helper para guardar notas
const saveNotes = (notes) => {
  fs.writeFileSync(notesFilePath, JSON.stringify(notes, null, 2));
};

// OBTENER notas del usuario autenticado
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
    
    const notes = readNotes();
    // Filtrar notas solo del usuario autenticado
    const userNotes = notes.filter(note => note.userId === userId);
    
    res.json({
      success: true,
      count: userNotes.length,
      data: userNotes
    });
  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al obtener notas'
    });
  }
});

// CREAR nueva nota
router.post('/', (req, res) => {
  try {
    const { title, content, category, userId } = req.body;

    // Validaciones
    if (!title || !userId) {
      return res.status(400).json({
        success: false,
        message: 'Título y userId son requeridos'
      });
    }

    const notes = readNotes();

    // Crear nueva nota
    const newNote = {
      id: uuidv4(),
      title,
      content: content || '',
      category: category || 'General',
      createdAt: new Date().toISOString(),
      userId
    };

    notes.push(newNote);
    saveNotes(notes);

    res.status(201).json({
      success: true,
      message: 'Nota creada exitosamente',
      data: newNote
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al crear nota'
    });
  }
});

// ACTUALIZAR nota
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

    const notes = readNotes();
    const noteIndex = notes.findIndex(note => note.id === id);

    if (noteIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Nota no encontrada'
      });
    }

    // Verificar que la nota pertenezca al usuario
    if (notes[noteIndex].userId !== userId) {
      return res.status(403).json({
        success: false,
        message: 'No tienes permiso para actualizar esta nota'
      });
    }

    // Actualizar nota (mantener userId original)
    notes[noteIndex] = { ...notes[noteIndex], ...updates, userId: notes[noteIndex].userId };
    saveNotes(notes);

    res.json({
      success: true,
      message: 'Nota actualizada exitosamente',
      data: notes[noteIndex]
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al actualizar nota'
    });
  }
});

// ELIMINAR nota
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

    const notes = readNotes();
    const noteIndex = notes.findIndex(note => note.id === id);

    if (noteIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Nota no encontrada'
      });
    }

    // Verificar que la nota pertenezca al usuario
    if (notes[noteIndex].userId !== userId) {
      return res.status(403).json({
        success: false,
        message: 'No tienes permiso para eliminar esta nota'
      });
    }

    // Eliminar nota
    notes.splice(noteIndex, 1);
    saveNotes(notes);

    res.json({
      success: true,
      message: 'Nota eliminada exitosamente'
    });

  } catch (error) {
    res.status(500).json({
      success: false,
      message: 'Error al eliminar nota'
    });
  }
});

module.exports = router;