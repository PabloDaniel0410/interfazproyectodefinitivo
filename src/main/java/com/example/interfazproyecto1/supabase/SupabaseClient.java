package com.example.interfazproyecto1.supabase;

import com.example.interfazproyecto1.Libro;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SupabaseClient {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final String BASE_URL = "https://iackhhtubsqweuttojpe.supabase.co/rest/v1";

    // IMPORTANTE: Necesitas obtener la "anon" key desde tu panel de Supabase
    // Ve a Project Settings > API > anon public
    private static final String ANON_KEY = "sb_publishable_droxdltXWqL9pb3gnQ4ubg_EHNqJxfr";


    private static HttpRequest.Builder baseRequest(String url) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("apikey", ANON_KEY)
                .header("Authorization", "Bearer " + ANON_KEY)
                .header("Content-Type", "application/json")
                .header("Prefer", "return=representation");
    }

    /* ================= LOGIN ================= */
    public static JSONObject login(String username, String password) throws Exception {
        String url = BASE_URL + "/users?username=eq." + URLEncoder.encode(username, StandardCharsets.UTF_8)
                + "&password=eq." + URLEncoder.encode(password, StandardCharsets.UTF_8);

        HttpRequest request = baseRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONArray arr = new JSONArray(response.body());
        return arr.isEmpty() ? null : arr.getJSONObject(0);
    }

    /* ================= BUSCAR USUARIO POR EMAIL ================= */
    public static JSONObject buscarUsuarioPorEmail(String email) throws Exception {
        String url = BASE_URL + "/users?username=eq." + URLEncoder.encode(email, StandardCharsets.UTF_8);

        HttpRequest request = baseRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONArray arr = new JSONArray(response.body());
        return arr.isEmpty() ? null : arr.getJSONObject(0);
    }

    /* ================= REGISTRO ================= */
    public static JSONObject registrarUsuario(String username, String password) throws Exception {
        JSONObject body = new JSONObject();
        body.put("username", username);
        body.put("password", password);

        HttpRequest request = baseRequest(BASE_URL + "/users")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            JSONArray arr = new JSONArray(response.body());
            return arr.getJSONObject(0);
        }
        return null;
    }

    /* ================= REGISTRAR ALUMNO ================= */
    public static JSONObject registrarAlumno(int idUser, String nombre, String nia) throws Exception {
        JSONObject body = new JSONObject();
        body.put("iduser", idUser);
        body.put("nombre", nombre);
        body.put("nia", nia);

        HttpRequest request = baseRequest(BASE_URL + "/alumnos")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 201) {
            JSONArray arr = new JSONArray(response.body());
            return arr.getJSONObject(0);
        }
        return null;
    }

    /* ================= ROL ================= */
    public static String obtenerRol(int idUser) throws Exception {
        String url = BASE_URL + "/user_roles?iduser=eq." + idUser + "&select=roles(nombre)";

        HttpRequest request = baseRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONArray arr = new JSONArray(response.body());

        if (arr.isEmpty()) {
            return "alumno"; // Por defecto
        }

        return arr.getJSONObject(0).getJSONObject("roles").getString("nombre");
    }

    /* ================= LIBROS - OBTENER TODOS ================= */
    public static List<Libro> obtenerTodosLibros() throws Exception {
        HttpRequest request = baseRequest(BASE_URL + "/libros?select=*").GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONArray arr = new JSONArray(response.body());
        List<Libro> lista = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject l = arr.getJSONObject(i);
            lista.add(new Libro(
                    l.getInt("idlibro"),
                    l.getString("nombre"),
                    l.optString("editorial", ""),
                    l.optString("isbn", ""),
                    l.optString("autor", "")
            ));
        }

        return lista;
    }

    /* ================= LIBROS - AGREGAR ================= */
    public static boolean agregarLibro(String nombre, String autor, String isbn, String editorial) throws Exception {
        JSONObject body = new JSONObject();
        body.put("nombre", nombre);
        body.put("autor", autor != null && !autor.trim().isEmpty() ? autor : JSONObject.NULL);
        body.put("isbn", isbn != null && !isbn.trim().isEmpty() ? isbn : JSONObject.NULL);
        body.put("editorial", editorial != null && !editorial.trim().isEmpty() ? editorial : JSONObject.NULL);

        HttpRequest request = baseRequest(BASE_URL + "/libros")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 201;
    }

    /* ================= LIBROS - ACTUALIZAR ================= */
    public static boolean actualizarLibro(int idLibro, String nombre, String autor, String isbn, String editorial) throws Exception {
        JSONObject body = new JSONObject();
        body.put("nombre", nombre);
        body.put("autor", autor != null && !autor.trim().isEmpty() ? autor : JSONObject.NULL);
        body.put("isbn", isbn != null && !isbn.trim().isEmpty() ? isbn : JSONObject.NULL);
        body.put("editorial", editorial != null && !editorial.trim().isEmpty() ? editorial : JSONObject.NULL);

        String url = BASE_URL + "/libros?idlibro=eq." + idLibro;

        HttpRequest request = baseRequest(url)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 200;
    }

    /* ================= LIBROS - ELIMINAR ================= */
    public static boolean eliminarLibro(int idLibro) throws Exception {
        String url = BASE_URL + "/libros?idlibro=eq." + idLibro;

        HttpRequest request = baseRequest(url)
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 204 || response.statusCode() == 200;
    }

    /* ================= LIBROS POR CURSO ================= */
    public static List<Libro> obtenerLibrosPorCurso(int idCurso) throws Exception {
        String url = BASE_URL + "/curso_libro?idcurso=eq." + idCurso + "&select=libros(idlibro,nombre,editorial,isbn,autor)";

        HttpRequest request = baseRequest(url).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONArray arr = new JSONArray(response.body());
        List<Libro> lista = new ArrayList<>();

        for (int i = 0; i < arr.length(); i++) {
            JSONObject l = arr.getJSONObject(i).getJSONObject("libros");
            lista.add(new Libro(
                    l.getInt("idlibro"),
                    l.getString("nombre"),
                    l.optString("editorial", ""),
                    l.optString("isbn", ""),
                    l.optString("autor", "")
            ));
        }

        return lista;
    }

    /* ================= ACTUALIZAR CONTRASEÑA ================= */
    public static boolean actualizarPassword(int idUser, String nuevaPassword) throws Exception {
        JSONObject body = new JSONObject();
        body.put("password", nuevaPassword);

        String url = BASE_URL + "/users?iduser=eq." + idUser;

        HttpRequest request = baseRequest(url)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 200;
    }

    /* ================= MÉT0DO GENÉRICO GET ================= */
    public static HttpResponse<String> get(String tabla) throws Exception {
        HttpRequest request = baseRequest(BASE_URL + "/" + tabla).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}