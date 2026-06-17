package com.krishna.vidyarthisathi.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.krishna.vidyarthisathi.entity.*;
import com.krishna.vidyarthisathi.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;

@Service
public class GoogleClassroomService {

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private ClassroomSyncLogRepository syncLogRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public boolean isConnected(User user) {
        OAuth2AuthorizedClient client = authorizedClientService
                .loadAuthorizedClient("google", user.getEmail());
        return client != null;
    }

    public ClassroomSyncLog getLastSync(User user) {
        return syncLogRepository.findTopByUserOrderBySyncedAtDesc(user);
    }

    public List<ClassroomSyncLog> getSyncHistory(User user) {
        return syncLogRepository.findByUserOrderBySyncedAtDesc(user);
    }

    @Transactional
    public void syncAssignments(User user) {
        OAuth2AuthorizedClient client = authorizedClientService
                .loadAuthorizedClient("google", user.getEmail());

        if (client == null) {
            ClassroomSyncLog failedLog = new ClassroomSyncLog();
            failedLog.setUser(user);
            failedLog.setStatus("FAILED");
            failedLog.setMessage("Google Classroom not connected. Please connect first.");
            syncLogRepository.save(failedLog);
            return;
        }

        String accessToken = client.getAccessToken().getTokenValue();

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<?> entity = new HttpEntity<>(headers);

            String coursesUrl = "https://classroom.googleapis.com/v1/courses";
            ResponseEntity<String> coursesResponse = restTemplate.exchange(
                    coursesUrl, HttpMethod.GET, entity, String.class);

            JsonNode coursesRoot = objectMapper.readTree(coursesResponse.getBody());
            JsonNode courses = coursesRoot.get("courses");

            int coursesFound = 0;
            int assignmentsSynced = 0;
            List<String> errors = new ArrayList<>();

            if (courses != null) {
                coursesFound = courses.size();

                for (JsonNode course : courses) {
                    String courseId = course.get("id").asText();
                    String courseName = course.get("name").asText();

                    Subject matchedSubject = findMatchingSubject(courseName);
                    if (matchedSubject == null) continue;

                    String courseworkUrl = "https://classroom.googleapis.com/v1/courses/"
                            + courseId + "/courseWork";
                    ResponseEntity<String> cwResponse = restTemplate.exchange(
                            courseworkUrl, HttpMethod.GET, entity, String.class);

                    JsonNode cwRoot = objectMapper.readTree(cwResponse.getBody());
                    JsonNode courseWorks = cwRoot.get("courseWork");

                    if (courseWorks != null) {
                        for (JsonNode cw : courseWorks) {
                            String externalId = cw.get("id").asText();

                            if (assignmentRepository.findByExternalId(externalId).isPresent()) {
                                continue;
                            }

                            String title = cw.get("title").asText();
                            String description = cw.has("description")
                                    ? cw.get("description").asText() : "";

                            LocalDate dueDate = null;
                            if (cw.has("dueDate")) {
                                JsonNode dueDateNode = cw.get("dueDate");
                                int year = dueDateNode.get("year").asInt();
                                int month = dueDateNode.get("month").asInt();
                                int day = dueDateNode.get("day").asInt();
                                dueDate = LocalDate.of(year, month, day);
                            }
                            if (dueDate == null) {
                                dueDate = LocalDate.now().plusDays(7);
                            }

                            Assignment assignment = new Assignment();
                            assignment.setTitle(title);
                            assignment.setDescription(description);
                            assignment.setSubject(matchedSubject);
                            assignment.setCreatedBy(user);
                            assignment.setDueDate(dueDate);
                            assignment.setStatus("PENDING");
                            assignment.setSource("GOOGLE_CLASSROOM");
                            assignment.setExternalId(externalId);

                            assignmentRepository.save(assignment);
                            assignmentsSynced++;
                        }
                    }
                }
            }

            ClassroomSyncLog syncLog = new ClassroomSyncLog();
            syncLog.setUser(user);
            syncLog.setStatus("SUCCESS");
            syncLog.setCoursesFound(coursesFound);
            syncLog.setAssignmentsSynced(assignmentsSynced);
            syncLog.setMessage("Synced " + assignmentsSynced + " assignments from "
                    + coursesFound + " courses");
            if (!errors.isEmpty()) {
                syncLog.setMessage(syncLog.getMessage() + ". Warnings: "
                        + String.join("; ", errors));
            }
            syncLogRepository.save(syncLog);

        } catch (Exception e) {
            ClassroomSyncLog failedLog = new ClassroomSyncLog();
            failedLog.setUser(user);
            failedLog.setStatus("FAILED");
            failedLog.setMessage("Sync failed: " + e.getMessage());
            syncLogRepository.save(failedLog);
        }
    }

    private Subject findMatchingSubject(String courseName) {
        List<Subject> allSubjects = subjectRepository.findAll();
        String lowerName = courseName.toLowerCase();

        for (Subject subject : allSubjects) {
            if (lowerName.contains(subject.getSubjectName().toLowerCase())
                    || lowerName.contains(subject.getSubjectCode().toLowerCase())
                    || subject.getSubjectName().toLowerCase().contains(lowerName)) {
                return subject;
            }
        }
        return null;
    }
}
