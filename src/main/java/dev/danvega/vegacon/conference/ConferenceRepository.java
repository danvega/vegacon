package dev.danvega.vegacon.conference;

import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;

public interface ConferenceRepository extends ListCrudRepository<Conference, Long> {

	Optional<Conference> findFirstByOrderByStartsOnDesc();

}
