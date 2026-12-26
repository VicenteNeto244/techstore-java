package com.techstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Guarda apenas os metadados do cartão (últimos 4 dígitos, bandeira, validade).
 * O número completo e o CVV nunca são armazenados.
 */
@Entity
@Table(name = "cartoes_salvos")
@Getter
@Setter
@NoArgsConstructor
public class CartaoSalvo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "nome_titular", nullable = false, length = 100)
    private String nomeTitular;

    @Column(nullable = false, length = 30)
    private String bandeira;

    @Column(name = "ultimos_quatro", nullable = false, length = 4)
    private String ultimosQuatro;

    @Column(name = "validade_mes", nullable = false)
    private Integer validadeMes;

    @Column(name = "validade_ano", nullable = false)
    private Integer validadeAno;

    @CreationTimestamp
    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;
}
