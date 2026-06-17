package at.fvie.swingapp.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "items")
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "[name]")
    private String name;
    
    @Column(name = "[category]")
    private String category;
    
    @Column(name = "[value]")
    private Double value;
    
    @Column(name = "[quantity]")
    private Integer quantity;
}
