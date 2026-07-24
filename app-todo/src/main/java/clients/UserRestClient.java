package clients;

import dto.UserDto;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RegisterRestClient(configKey = "user-api")
public interface UserRestClient {

    @GET
    @Path("/{userId}")
    @Retry(maxRetries = 2, delay = 1000)
    @Fallback(fallbackMethod = "findByIdFallback")
    UserDto findById(@PathParam("userId") Long userId);

    default UserDto findByIdFallback(Long userId) {
        return UserDto.builder()
                .id(userId)
                .name("Unknown User")
                .build();
    }

}
