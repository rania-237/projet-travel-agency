package tn.isamm.travelagency.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Destination {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String pays;
    private String ville;
    @Column(length = 1000)
    private String description;

    @OneToMany(mappedBy = "destination")
    private List<Voyage> voyages = new ArrayList<>();

    public Destination() {}
    public Destination(String pays, String ville, String description) {
        this.pays = pays; this.ville = ville; this.description = description;
    }
    public Long getId() { return id; }
    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Voyage> getVoyages() { return voyages; }
}
