package com.csci4050.csci_cinemas.model.data.entity;

import com.csci4050.csci_cinemas.model.data.embeddable.DateRange;
import com.csci4050.csci_cinemas.model.data.embeddable.Discount;
import com.csci4050.csci_cinemas.model.util.PromoStats;
import com.csci4050.csci_cinemas.model.util.TemporalShiftable;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;
import java.util.List;
import org.hibernate.validator.constraints.Length;

/**
 * A temporary promotional discount for a movie's showings
 */
@Entity
@Table(name = "promotions")
public class Promotion extends BaseCsciCinemasEntity implements TemporalShiftable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "promotion_id")
    private long id;

    /**
     * The {@link Movie} the promotion applies to
     */
    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * The name of the promotion
     */
    @Column(nullable = false)
    @Length(max = 128)
    private String name;

    /**
     * A brief description of the promotion
     */
    @Length(max = 512)
    private String description;

    /**
     * The promo code a customer can use at checkout to obtain the new, discounted ticket prices
     */
    @Column(nullable = false)
    @Length(max = 16)
    private String promoCode;

    /**
     * The price discount to apply to tickets
     */
    @Embedded
    private Discount discount;

    /**
     * The range of dates in which the promotion is active
     */
    @Embedded
    private DateRange dateRange;

    /**
     * The {@link Booking}s where the promotion was used at checkout
     */
    @OneToMany(mappedBy = "promotionUsed")
    private List<Booking> usedBy;

    @Transient
    private PromoStats stats;

    /**
     * Instantiates an uninitialized {@code Promotion}.
     */
    public Promotion() {}

    /**
     * Instantiates an absolute ticket price-based {@code Promotion}.
     *
     * @param movie the {@link Movie} the promotion applies to
     * @param name the name of the promotion
     * @param description a brief description of the promotion
     * @param promoCode the promo code a customer can use at checkout to obtain the new, discounted
     *                  ticket prices
     * @param discount the discount to apply to ticket prices
     * @param dateRange the range of dates in which the promotion is active
     */
    public Promotion(Movie movie, String name, String description, String promoCode,
        Discount discount, DateRange dateRange) {
        this.movie = movie;
        this.name = name;
        this.description = description;
        this.promoCode = promoCode;
        this.discount = discount;
        this.dateRange = dateRange;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public Discount getDiscount() {
        return discount;
    }

   public void setDiscount(Discount discount) {
        this.discount = discount;
   }

    public DateRange getDateRange() {
        return dateRange;
    }

    public void setDateRange(DateRange dateRange) {
        this.dateRange = dateRange;
    }

    public List<Booking> getUsedBy() {
        return usedBy;
    }

    public void setUsedBy(List<Booking> usedBy) {
        this.usedBy = usedBy;
    }

    @Override
    public void shift(LocalDateTime fromReference, LocalDateTime toReference) {
        this.dateRange.shift(fromReference, toReference);
    }

    public PromoStats getStats() {
        return stats;
    }

    public void setStats(PromoStats stats) {
        this.stats = stats;
    }
}
