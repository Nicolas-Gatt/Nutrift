package br.com.nutrifit.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "treino")
public class Treino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull(message = "O usuário é obrigatório")
    private Usuario usuario;

    @NotBlank(message = "O nome do treino é obrigatório")
    @Size(max = 100, message = "O nome do treino deve ter no máximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Min(value = 1, message = "A frequência semanal deve ser de pelo menos 1 dia")
    @Max(value = 7, message = "A frequência semanal máxima é de 7 dias")
    @Column(name = "frequencia_semanal")
    private Integer frequenciaSemanal = 3;

    @Column(name = "data_criacao")
    private LocalDate dataCriacao;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDate.now();
    }

    public Treino() {
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getFrequenciaSemanal() {
        return frequenciaSemanal;
    }

    public void setFrequenciaSemanal(Integer frequenciaSemanal) {
        this.frequenciaSemanal = frequenciaSemanal;
    }

    public LocalDate getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDate dataCriacao) {
        this.dataCriacao = dataCriacao;
    }
}
