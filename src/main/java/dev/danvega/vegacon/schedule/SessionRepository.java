package dev.danvega.vegacon.schedule;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;

public interface SessionRepository extends ListCrudRepository<Session, Long> {

	List<Session> findByConferenceIdOrderByStartsAt(Long conferenceId);

}
