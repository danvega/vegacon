package dev.danvega.vegacon.schedule;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;

public interface ScheduleBreakRepository extends ListCrudRepository<ScheduleBreak, Long> {

	List<ScheduleBreak> findByConferenceIdOrderByStartsAt(Long conferenceId);

}
