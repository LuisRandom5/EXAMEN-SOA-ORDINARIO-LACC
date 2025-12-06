package mx.edu.uav.cursos.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "cursos")
public class Curso {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String nombre;

  private LocalDate fecha_inicio;

  @Column(nullable = false)
  private int creditos;

  // --- GETTERS Y SETTERS MANUALES ---

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public LocalDate getFecha_inicio() {
    return fecha_inicio;
  }

  public void setFecha_inicio(LocalDate fecha_inicio) {
    this.fecha_inicio = fecha_inicio;
  }

  public int getCreditos() {
    return creditos;
  }

  public void setCreditos(int creditos) {
    this.creditos = creditos;
  }
}
