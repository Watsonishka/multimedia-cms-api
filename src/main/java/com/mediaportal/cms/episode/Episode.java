package com.mediaportal.cms.episode;

import com.mediaportal.cms.podcast.Podcast;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.mediaportal.cms.validation.MediaValidation;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;

import java.time.Duration;
import java.util.UUID;

@Entity
@Table(name = "episodes")
@Getter
@Setter
@NoArgsConstructor
public class Episode {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private int number;

    @Column(nullable = false)
    private String header;

    @Column(nullable = false)
    @NotBlank(message = "URL не может быть пустой")
    @Pattern(regexp = MediaValidation.URL_PATTERN, message = MediaValidation.URL_MESSAGE)
    private String URL;

    @Column(nullable = false)
    @DurationMin(seconds = 1, message = "Длительность должна быть не меньше одной секунды")
    @DurationMax(seconds = MediaValidation.MAX_DURATION_SECONDS, nanos = MediaValidation.MAX_DURATION_NANOS,
            message = MediaValidation.MAX_DURATION_MESSAGE)
    private Duration duration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;
}
