package fastclaims_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "claims_officers")
public class ClaimsOfficer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String market;

    public ClaimsOfficer() {}

    public ClaimsOfficer(String name, String email, String market) {
        this.name = name;
        this.email = email;
        this.market = market;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMarket() { return market; }
}