package dream.tech.learn.teamboard.service;

import dream.tech.learn.teamboard.domain.Project;
import dream.tech.learn.teamboard.repository.ProjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    ProjectRepository projects;

    private ProjectService service;

    @BeforeEach
    void setUp() {
        service = new ProjectService();
        service.projects = projects;
    }

    @Test
    void createInsertsANewKey() {
        Project p = project("OPS");
        when(projects.findByKey("OPS")).thenReturn(Optional.empty());
        when(projects.insert(p)).thenReturn(p);

        assertSame(p, service.create(p));
    }

    @Test
    void createRejectsATakenKey() {
        when(projects.findByKey("TB")).thenReturn(Optional.of(project("TB")));

        assertThrows(ProjectKeyTakenException.class, () -> service.create(project("TB")));
        verify(projects, never()).insert(any());
    }

    private static Project project(String key) {
        Project p = new Project();
        p.setProjectKey(key);
        p.setName("Name");
        return p;
    }
}
