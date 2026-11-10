package com.tienda.service;

import com.tienda.domain.Categoria;
import com.tienda.repository.CategoriaRepository;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CategoriaService {

    // El repositorio es final para asegurar la inmutabilidad
    private final CategoriaRepository categoriaRepository;
    private final FirebaseStorageService firebaseStorageService;

    public CategoriaService(CategoriaRepository categoriaRepository,
            FirebaseStorageService firebaseStorageService) {
        this.categoriaRepository = categoriaRepository;
        this.firebaseStorageService = firebaseStorageService;
    }

    @Transactional(readOnly = true)
    public List<Categoria> getCategorias(boolean activo) {
        if (activo) { //Sólo activos...
            return categoriaRepository.findByActivoTrue();
        }
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> getCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria);
    }

    @Transactional
    public void save(Categoria categoria, MultipartFile imagenFile) {
        // Si se está modificando y no se envió una ruta de imagen, se conserva la que ya existe
        if (categoria.getIdCategoria() != null
                && (categoria.getRutaImagen() == null || categoria.getRutaImagen().isBlank())) {
            categoriaRepository.findById(categoria.getIdCategoria())
                    .ifPresent(actual -> categoria.setRutaImagen(actual.getRutaImagen()));
        }

        Categoria guardada = categoriaRepository.save(categoria);

        if (imagenFile != null && !imagenFile.isEmpty()) { //Si pasaron una imagen...
            try {
                String rutaImagen = firebaseStorageService.uploadImage(
                        imagenFile, "categoria", guardada.getIdCategoria());
                guardada.setRutaImagen(rutaImagen);
                categoriaRepository.save(guardada);
            } catch (IOException e) {
                // No se oculta el error: se revierte la transacción y se informa
                throw new IllegalStateException("No se pudo subir la imagen de la categoría.", e);
            }
        }
    }

    @Transactional
    public void delete(Integer idCategoria) {
        // Verifica si la categoría existe antes de intentar eliminarla
        if (idCategoria == null || !categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("La categoría con ID " + idCategoria + " no existe.");
        }
        try {
            categoriaRepository.deleteById(idCategoria);
            // Fuerza el DELETE ahora para que el error de integridad se capture aquí
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar la categoría. Tiene datos asociados.", e);
        }
    }
}
