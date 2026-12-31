package com.inventario;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.inventario.usuario.Rol;
import com.inventario.usuario.UsuarioRepository;
import com.inventario.usuario.UsuarioRequest;
import com.inventario.usuario.UsuarioService;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Prueba de integración: arranca todo el programa y le hace pedidos como los de Swagger.
 * Con @Transactional, lo que guarda cada prueba se borra al terminar.
 */
@SpringBootTest(properties = "ADMIN_PASSWORD=clave-admin")
@AutoConfigureMockMvc
@Transactional
class InventarioApiTest {

    @Autowired
    private MockMvc api;
    @Autowired
    private UsuarioService usuarios;
    @Autowired
    private UsuarioRepository usuariosGuardados;

    private String admin;
    private String almacenero;

    @BeforeEach
    void entrar() throws Exception {
        usuarios.crear(new UsuarioRequest("luis", "clave1234", Rol.ALMACENERO));
        admin = login("admin", "clave-admin");
        almacenero = login("luis", "clave1234");
    }

    @Test
    void sinTokenNoSePuedeEntrar() throws Exception {
        api.perform(get("/api/productos")).andExpect(status().isUnauthorized());
    }

    @Test
    void conClaveIncorrectaNoSePuedeEntrar() throws Exception {
        pedir(post("/api/login"), null, "{\"nombre\":\"admin\",\"clave\":\"otra\"}")
                .andExpect(status().isUnauthorized());
    }

    @Test
    void laClaveSeGuardaCifrada() {
        String guardada = usuariosGuardados.findByNombre("luis").orElseThrow().getClaveCifrada();

        assertNotEquals("clave1234", guardada);
    }

    @Test
    void elAlmaceneroNoPuedeCrearProductos() throws Exception {
        pedir(post("/api/productos"), almacenero, producto("GAS-001")).andExpect(status().isForbidden());
    }

    @Test
    void noSePuedeRepetirElCodigo() throws Exception {
        crearProducto("GAS-001");

        pedir(post("/api/productos"), admin, producto("GAS-001")).andExpect(status().isConflict());
    }

    @Test
    void elMovimientoCambiaElStockYGuardaQuienLoHizo() throws Exception {
        int id = crearProducto("GAS-001");

        mover(id, "ENTRADA", 20).andExpect(status().isCreated());
        mover(id, "SALIDA", 5)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.stockResultante").value(15))
                .andExpect(jsonPath("$.usuario").value("luis"));
    }

    @Test
    void noSePuedeSacarMasDeLoQueHay() throws Exception {
        int id = crearProducto("GAS-001");
        mover(id, "ENTRADA", 3);

        mover(id, "SALIDA", 4).andExpect(status().isConflict());

        pedir(get("/api/productos/" + id), almacenero, null).andExpect(jsonPath("$.stock").value(3));
    }

    @Test
    void porReponerMuestraSoloLosQueEstanBajoSuMinimo() throws Exception {
        int gaseosa = crearProducto("GAS-001"); // mínimo 10
        int agua = crearProducto("AGU-001"); // mínimo 10
        mover(gaseosa, "ENTRADA", 9);
        mover(agua, "ENTRADA", 10);

        pedir(get("/api/productos/por-reponer"), admin, null)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(gaseosa));
    }

    @Test
    void noSePuedeEliminarUnProductoConMovimientos() throws Exception {
        int id = crearProducto("GAS-001");
        mover(id, "ENTRADA", 1);

        pedir(delete("/api/productos/" + id), admin, null).andExpect(status().isConflict());
    }

    // --- Ayudas para no repetir código ---

    private String login(String nombre, String clave) throws Exception {
        String respuesta = pedir(post("/api/login"), null,
                "{\"nombre\":\"%s\",\"clave\":\"%s\"}".formatted(nombre, clave))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.token");
    }

    private int crearProducto(String codigo) throws Exception {
        String respuesta = pedir(post("/api/productos"), admin, producto(codigo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.id");
    }

    private String producto(String codigo) {
        return "{\"codigo\":\"%s\",\"nombre\":\"Gaseosa\",\"precio\":3.50,\"stockMinimo\":10}".formatted(codigo);
    }

    private ResultActions mover(int productoId, String tipo, int cantidad) throws Exception {
        return pedir(post("/api/movimientos"), almacenero,
                "{\"productoId\":%d,\"tipo\":\"%s\",\"cantidad\":%d}".formatted(productoId, tipo, cantidad));
    }

    private ResultActions pedir(MockHttpServletRequestBuilder pedido, String token, String cuerpo) throws Exception {
        if (token != null) {
            pedido.header("Authorization", "Bearer " + token);
        }
        if (cuerpo != null) {
            pedido.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
        }
        return api.perform(pedido);
    }
}
