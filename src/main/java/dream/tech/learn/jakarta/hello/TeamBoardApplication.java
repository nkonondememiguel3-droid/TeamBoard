package dream.tech.learn.jakarta.hello;

import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.ApplicationPath;

@ApplicationPath("teamBoard")
public class TeamBoardApplication extends Application {
    // Needed to enable Jakarta REST and specify path.
}
