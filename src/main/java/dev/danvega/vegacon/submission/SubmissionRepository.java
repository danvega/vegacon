package dev.danvega.vegacon.submission;

import java.util.List;

import org.springframework.data.repository.ListCrudRepository;

public interface SubmissionRepository extends ListCrudRepository<Submission, Long> {

	List<Submission> findByConferenceIdAndSpeakerIdOrderBySubmittedAtDesc(Long conferenceId, Long speakerId);

	long countByConferenceIdAndSpeakerIdAndStatusNot(Long conferenceId, Long speakerId, Status status);

	List<Submission> findByConferenceIdAndStatusOrderBySubmittedAt(Long conferenceId, Status status);

	long countByConferenceIdAndStatus(Long conferenceId, Status status);

}
