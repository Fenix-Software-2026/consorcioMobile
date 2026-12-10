package com.ispc.consorciomobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.ispc.consorciomobile.model.Reclamo;
import com.ispc.consorciomobile.network.ApiService;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ReclamoRepositoryTest {

    private MockWebServer mockWebServer;
    private ApiService apiService;

    @Before
    public void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // URL base inyectable hacia el servidor mock local
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(mockWebServer.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    @After
    public void tearDown() throws IOException {
        mockWebServer.shutdown();
    }


    // GET
    @Test
    public void obtenerReclamos_respuesta200_convierteJsonCorrectamente() throws Exception {
        // Arrange
        String jsonResponse = "[{\"id\": 1, \"titulo\": \"Fuga de agua\", \"estado\": \"pendiente\"}]";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody(jsonResponse));

        // Act
        Call<List<Reclamo>> call = apiService.obtenerReclamos();
        Response<List<Reclamo>> response = call.execute();
        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals("GET", request.getMethod());
        assertEquals("/api/reclamos/", request.getPath());

        // Assert
        assertTrue(response.isSuccessful());
        assertNotNull(response.body());
        assertEquals(1, response.body().size());
        assertEquals("Fuga de agua", response.body().get(0).getTitulo());
    }

    @Test
    public void obtenerReclamos_respuesta500_manejaErrorSinRomperse() throws Exception {
        // Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        // Act
        Call<List<Reclamo>> call = apiService.obtenerReclamos();
        Response<List<Reclamo>> response = call.execute();

        // Assert
        assertFalse(response.isSuccessful());
        assertEquals(500, response.code());
    }


    @Test
    public void obtenerReclamos_respuesta401_retornaNoAutorizado() throws Exception {
        //Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(401));
        //Act
        Response<List<Reclamo>> response = apiService.obtenerReclamos().execute();
        //Assert
        assertFalse(response.isSuccessful());
        assertEquals(401, response.code());
    }
    @Test
    public void obtenerReclamos_listaVacia_retornaListaVacia()
            throws Exception {

        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("[]"));

        // Act
        Response<List<Reclamo>> response =
                apiService.obtenerReclamos().execute();

        // Assert
        assertTrue(response.isSuccessful());
        assertNotNull(response.body());
        assertTrue(response.body().isEmpty());
    }

    @Test
    public void obtenerReclamos_sinConexion_lanzaIOException()
            throws Exception {
        //Arrenge
        mockWebServer.shutdown();

        assertThrows(IOException.class, () ->
                apiService.obtenerReclamos().execute());
    }


    //POST

    @Test
    public void crearReclamo_enviaPostCorrectamente() throws Exception {
        // Arrange
        String jsonResponse = "{\"id\": 10, \"titulo\": \"Facturacion\", \"estado\": \"pendiente\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(201)
                .setBody(jsonResponse));

        Reclamo pruebaReclamo = new Reclamo();
        pruebaReclamo.setTitulo("Facturacion");
        pruebaReclamo.setDescripcion("Error en expensa");
        pruebaReclamo.setCategoria("administracion");
        // Act
        Call<Reclamo> call = apiService.crearReclamo(pruebaReclamo);
        Response<Reclamo> response = call.execute();

        // Assert
        // Captura la peticion que Retrofit envia al servidor
        RecordedRequest recordedRequest = mockWebServer.takeRequest();
        // Verificar endpoint
        assertEquals("/api/reclamos/", recordedRequest.getPath());
        // Verificar respuesta HTTP
        assertTrue(response.isSuccessful());
        assertEquals(201, response.code());
        // Verificar objeto recibido
        assertNotNull(response.body());
        assertEquals("Facturacion", response.body().getTitulo());
        // Verificar encabezado JSON
        assertTrue(recordedRequest.getHeader("Content-Type")
                .startsWith("application/json"));
        assertEquals("POST", recordedRequest.getMethod());
        String requestBody = recordedRequest.getBody().readUtf8();
        assertTrue(requestBody.contains("\"titulo\":\"Facturacion\""));
        assertTrue(requestBody.contains("\"descripcion\":\"Error en expensa\""));
        assertTrue(requestBody.contains("\"categoria\":\"administracion\""));
            }

    @Test
    public void crearReclamo_datosInvalidos_retorna400() throws Exception {
       //Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(400)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"titulo\":[\"Este campo es obligatorio.\"]}"));

        Reclamo reclamoInvalido = new Reclamo();
        reclamoInvalido.setTitulo("");
        reclamoInvalido.setDescripcion("Error en expensa");
        reclamoInvalido.setCategoria("administracion");
        //Act
        Response<Reclamo> response = apiService.crearReclamo(reclamoInvalido).execute();
        //Assert
        assertFalse(response.isSuccessful());
        assertEquals(400, response.code());
    }


    @Test
    public void crearReclamo_sinPermisos_retorna403() throws Exception {
     //Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(403));

        Reclamo pruebaReclamo = new Reclamo();
        pruebaReclamo.setTitulo("Facturacion");
        pruebaReclamo.setDescripcion("Error en expensa");
        pruebaReclamo.setCategoria("administracion");
        //Act
        Response<Reclamo> response = apiService.crearReclamo(pruebaReclamo).execute();
        //Assert
        assertFalse(response.isSuccessful());
        assertEquals(403, response.code());
    }

    @Test
    public void actualizarEstadoReclamo_noEncontrado_retorna404() throws Exception {
        //Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        Map<String, String> body = new HashMap<>();
        body.put("estado", "resuelto");
        //Act
        Response<Reclamo> response = apiService.actualizarEstadoReclamo(999, body).execute();
        //Assert
        assertFalse(response.isSuccessful());
        assertEquals(404, response.code());
    }


    //PATCH

    @Test
    public void actualizarEstado_enviaPatchCorrecto() throws Exception {
        // Arrange
        String jsonResponse = "{\"id\": 1, \"titulo\": \"Fuga de agua\", \"estado\": \"en_proceso\"}";
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(jsonResponse));

        Map<String, String> body = new HashMap<>();
        body.put("estado", "en_proceso");

        // Act
        Response<Reclamo> response = apiService.actualizarEstadoReclamo(1, body).execute();
        RecordedRequest recordedRequest = mockWebServer.takeRequest();

        // Assert
        assertEquals("PATCH", recordedRequest.getMethod());

        String path = recordedRequest.getPath();
        assertNotNull(path);
        assertTrue(path.contains("api/reclamos/1/"));

        assertNotNull(recordedRequest.getBody());
        String requestBody = recordedRequest.getBody().readUtf8();
        assertTrue(requestBody.contains("\"estado\":\"en_proceso\""));

        assertEquals(200, response.code());
        assertNotNull(response.body());
        assertEquals("en_proceso", response.body().getEstado());
    }

    @Test
    public void actualizarEstadoReclamo_sinPermisos_retorna403() throws Exception {
        //Arrange
        mockWebServer.enqueue(new MockResponse().setResponseCode(403));

        Map<String, String> body = new HashMap<>();
        body.put("estado", "resuelto");
        //Act
        Response<Reclamo> response = apiService.actualizarEstadoReclamo(1, body).execute();

        //Assert
        assertFalse(response.isSuccessful());
        assertEquals(403, response.code());
    }

    @Test
    public void actualizarEstado_estadoInvalido_retorna400()
            throws Exception {

        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(400));

        Map<String, String> body = new HashMap<>();
        body.put("estado", "estado_inexistente");

        // Act
        Response<Reclamo> response =
                apiService.actualizarEstadoReclamo(1, body).execute();

        // Assert
        assertFalse(response.isSuccessful());
        assertEquals(400, response.code());
    }
    }