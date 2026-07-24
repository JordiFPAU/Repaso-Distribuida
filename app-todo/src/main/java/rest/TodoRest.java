package rest;

import clients.UserRestClient;
import db.Todo;
import dto.TodoDto;
import dto.UserDto;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import repo.TodoRepository;

import java.util.List;

@Path("/todos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TodoRest {

    @Inject
    @RestClient
    UserRestClient userRestClient;

    @Inject
    TodoRepository todoRepository;

    @GET
    public List<Todo> getAll() {
        return todoRepository.listAll();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") Long id) {
        return todoRepository.findByIdOptional(id)
                .map(Response::ok).orElse(Response.status(Response.Status.NOT_FOUND)).build();
    }

    @POST
    @Transactional
    public Response create(Todo todo) {
        todoRepository.persist(todo);
        return Response.status(Response.Status.CREATED).entity(todo).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response update(@PathParam("id") Long id, Todo todo) {

        return todoRepository.findByIdOptional(id)
                .map(existing -> {
                    existing.setTitle(todo.getTitle());
                    existing.setCompleted(todo.getCompleted());
                    return Response.ok().entity(existing).build();
                })
                .orElse(Response.status(Response.Status.NOT_FOUND).build());

    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        todoRepository.deleteById(id);
        return Response.status(Response.Status.NO_CONTENT).build();
    }

    @GET
    @Path("/user/{userId}")
    public List<TodoDto> getByUser(@PathParam("userId") Long userId){
        UserDto user = userRestClient.findById(userId);

        return todoRepository.findByUserId(userId)
                .stream()
                .map(
                        todo -> TodoDto.builder()
                                .id(todo.getId())
                                .userName(user.getName())
                                .title(todo.getTitle())
                                .completed(todo.getCompleted())
                                .build())
                .toList();

    }
}