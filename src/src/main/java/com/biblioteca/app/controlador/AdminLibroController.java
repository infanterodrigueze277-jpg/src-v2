package com.biblioteca.app.controlador;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.biblioteca.app.modelo.Libro;
import com.biblioteca.app.repositorio.AutorRepositorio;
import com.biblioteca.app.repositorio.CategoriaRepositorio;
import com.biblioteca.app.repositorio.EditorialRepositorio;
import com.biblioteca.app.repositorio.LibroRepositorio;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;

@Controller
@RequestMapping("/admin/libros")
public class AdminLibroController {

    private final LibroRepositorio libroRepo;
    private final AutorRepositorio autorRepo;
    private final EditorialRepositorio editorialRepo;
    private final CategoriaRepositorio categoriaRepo;

    public AdminLibroController(LibroRepositorio libroRepo, AutorRepositorio autorRepo,
            EditorialRepositorio editorialRepo, CategoriaRepositorio categoriaRepo) {
        this.libroRepo = libroRepo;
        this.autorRepo = autorRepo;
        this.editorialRepo = editorialRepo;
        this.categoriaRepo = categoriaRepo;
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @GetMapping("/lista")
    public String lista(Model m) {
        m.addAttribute("libros", libroRepo.findAll());
        return "admin/libro-lista";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @GetMapping("/nuevo")
    public String nuevoForm(Model m) {
        m.addAttribute("libro", new Libro());
        m.addAttribute("autores", autorRepo.findByActivoTrue());
        m.addAttribute("editoriales", editorialRepo.findByActivoTrue());
        m.addAttribute("categorias", categoriaRepo.findByActivoTrue());
        return "admin/libro-form";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable long id, Model m) {
        Libro libro = libroRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        m.addAttribute("libro", libro);
        m.addAttribute("autores", autorRepo.findByActivoTrue());
        m.addAttribute("editoriales", editorialRepo.findByActivoTrue());
        m.addAttribute("categorias", categoriaRepo.findByActivoTrue());
        return "admin/libro-form";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Libro libro, BindingResult result, Model m) {
        if (result.hasErrors()) {
            // Recargar datos para los dropdowns
            m.addAttribute("autores", autorRepo.findByActivoTrue());
            m.addAttribute("editoriales", editorialRepo.findByActivoTrue());
            m.addAttribute("categorias", categoriaRepo.findByActivoTrue());
            return "admin/libro-form";
        }

        // Validar ISBN único (si se proporciona)
        if (libro.getIsbn() != null && !libro.getIsbn().trim().isEmpty()) {
            Libro libroExistente = libroRepo.findByIsbn(libro.getIsbn()).orElse(null);
            // Solo rechazar si existe otro libro con el mismo ISBN Y tiene un ID diferente
            if (libroExistente != null) {
                // Si el libro que estamos editando tiene ID (edición) y es el mismo que el
                // existente, permitir
                if (libro.getId() != null && libroExistente.getId().equals(libro.getId())) {
                    // Es el mismo libro, permitir mantener su ISBN
                } else {
                    // Es un libro diferente con el mismo ISBN, rechazar
                    result.rejectValue("isbn", "error.libro", "Este ISBN ya está registrado en otro libro");
                    m.addAttribute("autores", autorRepo.findByActivoTrue());
                    m.addAttribute("editoriales", editorialRepo.findByActivoTrue());
                    m.addAttribute("categorias", categoriaRepo.findByActivoTrue());
                    return "admin/libro-form";
                }
            }
        }

        Libro libroToSave;

        if (libro.getId() == null) {
            // Nuevo libro: usar el objeto del formulario
            libroToSave = libro;
            libroToSave.setDisponibles(libro.getCopias());
        } else {
            // Edición: cargar el libro existente y actualizar sus campos
            libroToSave = libroRepo.findById(libro.getId())
                    .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + libro.getId()));

            // Actualizar todos los campos del libro existente
            libroToSave.setTitulo(libro.getTitulo());
            libroToSave.setIsbn(libro.getIsbn());
            libroToSave.setAnioPublicacion(libro.getAnioPublicacion());
            libroToSave.setDescripcion(libro.getDescripcion());
            libroToSave.setImagenUrl(libro.getImagenUrl());

            // Recalcular disponibles respetando préstamos activos
            int prestados = Math.max(0, libroToSave.getCopias() - libroToSave.getDisponibles());
            int nuevasCopias = Math.max(0, libro.getCopias());
            int nuevosDisponibles = Math.max(0, nuevasCopias - prestados);
            // Evitar que disponibles supere copias
            nuevosDisponibles = Math.min(nuevosDisponibles, nuevasCopias);
            libroToSave.setCopias(nuevasCopias);
            libroToSave.setDisponibles(nuevosDisponibles);
        }

        // Resolver relaciones por ID desde el formulario
        Long autorId = (libro.getAutor() != null) ? libro.getAutor().getId() : null;
        Long editorialId = (libro.getEditorial() != null) ? libro.getEditorial().getId() : null;
        Long categoriaId = (libro.getCategoria() != null) ? libro.getCategoria().getId() : null;

        libroToSave.setAutor(autorId != null ? autorRepo.findById(autorId).orElse(null) : null);
        libroToSave.setEditorial(editorialId != null ? editorialRepo.findById(editorialId).orElse(null) : null);
        libroToSave.setCategoria(categoriaId != null ? categoriaRepo.findById(categoriaId).orElse(null) : null);

        libroRepo.save(libroToSave);
        return "redirect:/admin/libros/lista";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id) {
        Libro libro = libroRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        libro.setActivo(false);
        libroRepo.save(libro);
        return "redirect:/admin/libros/lista";
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN', 'ROLE_BIBLIOTECARIO')")
    @GetMapping("/activar/{id}")
    public String activar(@PathVariable Long id) {
        Libro libro = libroRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID inválido: " + id));
        libro.setActivo(true);
        libroRepo.save(libro);
        return "redirect:/admin/libros/lista";
    }
}
