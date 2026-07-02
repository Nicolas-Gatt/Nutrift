package br.com.nutrifit.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;

@Entity
@Table(name = "refeicao")
public class Refeicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plano_alimentar_id", nullable = false)
    @NotNull(message = "O plano alimentar é obrigatório")
    private PlanoAlimentar planoAlimentar;

    @NotBlank(message = "O nome da refeição é obrigatório")
    @Size(max = 100, message = "O nome da refeição deve ter no máximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotNull(message = "O horário da refeição é obrigatório")
    @Column(nullable = false)
    private LocalTime horario;

    @NotBlank(message = "A descrição dos alimentos é obrigatória")
    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Min(value = 0, message = "As calorias devem ser positivas")
    private Integer calorias = 0;

    @DecimalMin(value = "0.0", message = "As proteínas devem ser positivas")
    @Column(name = "proteinas_g")
    private Double proteinas = 0.0;

    @DecimalMin(value = "0.0", message = "Os carboidratos devem ser positivos")
    @Column(name = "carboidratos_g")
    private Double carboidratos = 0.0;

    @DecimalMin(value = "0.0", message = "As gorduras devem ser positivas")
    @Column(name = "gorduras_g")
    private Double gorduras = 0.0;

    @Size(max = 20)
    @Column(name = "dia_semana", length = 20)
    private String diaSemana;

    @Size(max = 20)
    @Column(name = "periodo", length = 20)
    private String periodo;

    public Refeicao() {
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanoAlimentar getPlanoAlimentar() {
        return planoAlimentar;
    }

    public void setPlanoAlimentar(PlanoAlimentar planoAlimentar) {
        this.planoAlimentar = planoAlimentar;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getCalorias() {
        return calorias;
    }

    public void setCalorias(Integer calorias) {
        this.calorias = calorias;
    }

    public Double getProteinas() {
        return proteinas;
    }

    public void setProteinas(Double proteinas) {
        this.proteinas = proteinas;
    }

    public Double getCarboidratos() {
        return carboidratos;
    }

    public void setCarboidratos(Double carboidratos) {
        this.carboidratos = carboidratos;
    }

    public Double getGorduras() {
        return gorduras;
    }

    public void setGorduras(Double gorduras) {
        this.gorduras = gorduras;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public String getPeriodo() {
        return periodo;
    }

    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }
}
