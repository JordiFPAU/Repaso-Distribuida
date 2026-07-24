import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import io.vertx.ext.consul.CheckOptions;
import io.vertx.ext.consul.ConsulClient;
import io.vertx.ext.consul.ConsulClientOptions;
import io.vertx.ext.consul.ServiceOptions;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.util.List;

@ApplicationScoped
public class TodoLifecycle {

    @Inject
    @ConfigProperty(name = "consul.host", defaultValue = "127.0.0.1")
    String consulHost;

    @Inject
    @ConfigProperty(name = "consul.port", defaultValue = "8500")
    Integer consulPort;

    @Inject
    @ConfigProperty(name = "quarkus.http.port", defaultValue = "8080")
    Integer appPort;

    String serviceId;

    public void init(@Observes StartupEvent event, Vertx vertx) {
        try {
            var client = ConsulClient.create(vertx,
                    new ConsulClientOptions().setHost(consulHost).setPort(consulPort));
            String ip = InetAddress.getLocalHost().getHostAddress();
            serviceId = "app-todo-%s:%d".formatted(ip, appPort);

            var check = new CheckOptions()
                    .setHttp("http://%s:%d/ping".formatted(ip, appPort))
                    .setInterval("10s")
                    .setDeregisterAfter("10s");

            var tags = List.of(
                    "traefik.enable=true",
                    "traefik.http.routers.router-app-todo.rule=PathPrefix(`/app-todo`)",
                    "traefik.http.routers.router-app-todo.middlewares=middleware-todo",
                    "traefik.http.middlewares.middleware-todo.stripprefix.prefixes=/app-todo"
            );

            var opts = new ServiceOptions()
                    .setName("app-todo")
                    .setId(serviceId)
                    .setAddress(ip)
                    .setPort(appPort)
                    .setCheckOptions(check)
                    .setTags(tags);

            client.registerService(opts)
                    .onSuccess(it -> System.out.println("app-todo registrado en Consul: " + serviceId))
                    .onFailure(it -> System.out.println("Fallo registro Consul: " + it.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void destroy(@Observes ShutdownEvent event, Vertx vertx) {
        var client = ConsulClient.create(vertx,
                new ConsulClientOptions().setHost(consulHost).setPort(consulPort));
        client.deregisterService(serviceId)
                .onSuccess(it -> System.out.println("app-todo des-registrado: " + serviceId))
                .onFailure(it -> System.out.println("Fallo al des-registrar: " + it.getMessage()));
    }
}