package com.mhs.WebCrawler.ai.domain;

import com.mhs.WebCrawler.ai.feature.AIProductFeature;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
@Entity
@Table(name = "tbl_ai_domain")
public class AIDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String url;

    private String classLabel;

    private String status;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "domain_product_id", foreignKey = @ForeignKey(name = "FKdlbrkyd0qb94gin9r2wnt6d0j"))
    private AIProductFeature AIProductFeature;


}
