package es.ticketdesk;

import es.ticketdesk.dao.CategoryDao;
import es.ticketdesk.dao.TicketDao;
import es.ticketdesk.dao.UserDao;
import es.ticketdesk.db.Database;
import es.ticketdesk.model.Category;
import es.ticketdesk.model.Ticket;
import es.ticketdesk.model.User;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.sql.Connection;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Entrada de la aplicación y controlador de navegación JavaFX (vistas por código). */
public class Main extends Application {
    private Stage stage;
    private User session;
    private final UserDao userDao = new UserDao();
    private final TicketDao ticketDao = new TicketDao();
    private final CategoryDao categoryDao = new CategoryDao();

    public static void main(String[] args) { launch(args); }

    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("TicketDesk | Gestión de incidencias");
        stage.setMinWidth(1000);
        stage.setMinHeight(690);
        login();
        stage.show();
        Platform.runLater(this::checkDatabaseOnStartup);
    }

    private void display(Parent root) {
        Scene scene = new Scene(root, 1140, 760);
        var css = getClass().getResource("/ticketdesk.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        stage.setScene(scene);
    }

    private Label title(String value) {
        Label l = new Label(value); l.getStyleClass().add("title"); return l;
    }
    private Label muted(String value) {
        Label l = new Label(value); l.getStyleClass().add("muted"); l.setWrapText(true); return l;
    }
    private Button button(String value, Runnable callback, String css) {
        Button b = new Button(value);
        b.getStyleClass().add(css);
        b.setOnAction(e -> callback.run());
        return b;
    }
    private TextField field(String prompt) {
        TextField text = new TextField(); text.setPromptText(prompt); text.setMaxWidth(Double.MAX_VALUE); return text;
    }
    private PasswordField secretField(String prompt) {
        PasswordField text = new PasswordField(); text.setPromptText(prompt); text.setMaxWidth(Double.MAX_VALUE); return text;
    }
    private VBox group(String label, Node component) {
        VBox v = new VBox(6, new Label(label), component); v.getStyleClass().add("form-field"); return v;
    }
    private HBox actions(Node... nodes) {
        HBox h = new HBox(10, nodes); h.setAlignment(Pos.CENTER_LEFT); h.getStyleClass().add("action-row"); return h;
    }
    private void error(String heading, Exception exception) {
        String msg = exception.getMessage();
        if (exception instanceof SQLException) {
            msg = "No se pudo acceder a MySQL. Revisa que el servidor esté iniciado, que hayas importado " +
                  "sql/ticketdesk.sql. Desde la pantalla de acceso puedes pulsar «Configurar MySQL».\n\nDetalle: " + msg;
        }
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TicketDesk · Error"); alert.setHeaderText(heading);
        alert.setContentText(msg == null ? "Ocurrió un error inesperado." : msg);
        alert.getDialogPane().setMinWidth(560);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.setResizable(true);
        alert.showAndWait();
    }
    private void info(String heading, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setTitle("TicketDesk"); alert.setHeaderText(heading); alert.showAndWait();
    }
    private boolean confirm(String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.CANCEL, ButtonType.OK);
        alert.setTitle("TicketDesk · Confirmación");
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
    private boolean requireAdmin() {
        if (session != null && session.admin()) return true;
        error("Acceso denegado", new SecurityException("Esta sección está reservada al administrador."));
        return false;
    }

    /** Si falla la conexión inicial, permite introducir la contraseña sin editar Java o Maven. */
    private void checkDatabaseOnStartup() {
        try (Connection ignored = Database.connect()) {
            // Conexión verificada.
        } catch (SQLException ex) {
            configureDatabase();
        }
    }

    private void configureDatabase() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("TicketDesk · Configurar MySQL");
        dialog.setHeaderText("Conexión local con MySQL");
        ButtonType save = new ButtonType("Probar conexión", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        TextField urlField = field("jdbc:mysql://localhost:3306/ticketdesk");
        urlField.setText(Database.url());
        TextField userField = field("root");
        userField.setText(Database.user());
        PasswordField passField = secretField("Contraseña de MySQL (no se guarda en disco)");
        VBox form = new VBox(12,
                muted("Indica la contraseña de tu servidor MySQL local. Se utiliza solo durante esta ejecución; no queda guardada en el código."),
                group("URL JDBC", urlField), group("Usuario MySQL", userField),
                group("Contraseña MySQL", passField));
        form.setPrefWidth(490);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setMinWidth(590);
        dialog.showAndWait().ifPresent(choice -> {
            if (choice == save) {
                try {
                    Database.configure(urlField.getText(), userField.getText(), passField.getText());
                    try (Connection ignored = Database.connect()) {
                        info("Conexión correcta", "TicketDesk ya puede acceder a MySQL. Puedes iniciar sesión.");
                    }
                } catch (Exception ex) {
                    error("No se ha podido conectar con MySQL", ex);
                }
            }
        });
    }

    private Parent authLayout(String heading, String subtitle, Node form) {
        HBox root = new HBox(); root.getStyleClass().add("auth-root");
        VBox left = new VBox(22);
        left.getStyleClass().add("auth-intro"); left.setAlignment(Pos.CENTER_LEFT);
        Label logo = title("■ TicketDesk"); logo.getStyleClass().add("logo-light");
        Label slogan = new Label("Incidencias sin perder el seguimiento.");
        slogan.getStyleClass().add("hero"); slogan.setWrapText(true);
        left.getChildren().addAll(logo, slogan, muted("Centraliza los problemas de equipos y programas, consulta su estado y registra las soluciones."));
        VBox right = new VBox(16);
        right.getStyleClass().add("auth-form"); right.setAlignment(Pos.CENTER_LEFT);
        Label authTitle = title(heading);
        authTitle.setWrapText(true);
        authTitle.setMaxWidth(Double.MAX_VALUE);
        right.getChildren().addAll(authTitle, muted(subtitle), form);
        HBox.setHgrow(left, Priority.ALWAYS); HBox.setHgrow(right, Priority.ALWAYS);
        left.setMaxWidth(Double.MAX_VALUE); right.setMaxWidth(Double.MAX_VALUE);
        root.getChildren().addAll(left, right);
        return root;
    }

    private void login() {
        TextField email = field("nombre@empresa.com");
        PasswordField password = secretField("Contraseña");
        VBox fields = new VBox(16, group("Correo electrónico", email), group("Contraseña", password));
        Button enter = button("Entrar", () -> {
            try {
                User user = userDao.login(email.getText(), password.getText());
                if (user == null) { error("Credenciales incorrectas", new IllegalArgumentException("Correo o contraseña incorrectos, o cuenta desactivada.")); return; }
                session = user; tickets();
            } catch (Exception ex) { error("No se pudo iniciar sesión", ex); }
        }, "primary");
        enter.setDefaultButton(true);
        Button register = button("Crear cuenta nueva", this::register, "link");
        Button setup = button("Configurar MySQL", this::configureDatabase, "link");
        fields.getChildren().addAll(actions(enter, register), setup,
                muted("Proyecto DAM · JavaFX + JDBC + MySQL"));
        display(authLayout("Acceder a TicketDesk", "Introduce tus datos para acceder al panel.", fields));
    }

    private void register() {
        TextField name = field("Nombre y apellidos");
        TextField email = field("nombre@empresa.com");
        PasswordField password = secretField("Mínimo 8 caracteres");
        PasswordField repeat = secretField("Repite la contraseña");
        VBox form = new VBox(16, group("Nombre", name), group("Correo electrónico", email),
                group("Contraseña", password), group("Confirmación", repeat));
        form.getChildren().add(actions(
                button("Crear cuenta", () -> {
                    if (!password.getText().equals(repeat.getText())) {
                        error("Comprueba las contraseñas", new IllegalArgumentException("Las contraseñas no coinciden.")); return;
                    }
                    try {
                        userDao.register(name.getText(), email.getText(), password.getText());
                        info("Registro completado", "La cuenta se ha creado con el rol USUARIO. Ya puedes iniciar sesión.");
                        login();

                    } catch (Exception ex) {
                    	boolean correoDuplicado = false;
                    	Throwable causa = ex;

                    	while (causa != null) {
                    		if (causa instanceof java.sql.SQLException sqlEx
                    				&& sqlEx.getErrorCode() == 1062) {
                    			correoDuplicado = true;
                    			break;
                    		}
                    		causa = causa.getCause();
                    	}

                    	if (correoDuplicado) {
                    		info("Correo ya registrado",
                    				"Ya existe una cuenta con ese correo electrónico. Utiliza otro.");
                    	} else {
                    		error("No se pudo registrar la cuenta", ex);
                    	}
                    }

                }, "primary"), button("Volver al acceso", this::login, "secondary")));
        display(authLayout("Crear cuenta", "Los usuarios nuevos reciben el rol USUARIO.", form));
    }

    private Parent shell(String heading, String subtitle, Node body, String active) {
        BorderPane root = new BorderPane(); root.getStyleClass().add("app-root");
        HBox top = new HBox(20); top.getStyleClass().add("topbar"); top.setAlignment(Pos.CENTER_LEFT);
        Label brand = new Label("■ TicketDesk"); brand.getStyleClass().add("brand");
        Label note = muted("Proyecto de gestión de incidencias");
        Region spring = new Region(); HBox.setHgrow(spring, Priority.ALWAYS);
        top.getChildren().addAll(brand, note, spring, muted(session.name() + " · " + session.role()));
        root.setTop(top);

        VBox menu = new VBox(10); menu.getStyleClass().add("sidebar");
        menu.getChildren().add(muted(session.admin() ? "ADMINISTRACIÓN" : "MI ESPACIO"));
        nav(menu, session.admin() ? "Incidencias" : "Mis incidencias", "tickets", active, this::tickets);
        nav(menu, "Nueva incidencia", "new", active, () -> ticketForm(null));
        if (session.admin()) {
            nav(menu, "Usuarios", "users", active, this::users);
            nav(menu, "Categorías", "categories", active, this::categories);
        }
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        menu.getChildren().addAll(spacer, button("Cerrar sesión", () -> { session = null; login(); }, "nav-button"));
        root.setLeft(menu);

        VBox center = new VBox(18); center.getStyleClass().add("main-content");
        center.getChildren().addAll(title(heading), muted(subtitle), body);
        VBox.setVgrow(body, Priority.ALWAYS);
        root.setCenter(center);
        return root;
    }
    private void nav(VBox side, String name, String key, String active, Runnable navigate) {
        Button b = button(name, navigate, key.equals(active) ? "nav-active" : "nav-button");
        b.setMaxWidth(Double.MAX_VALUE); side.getChildren().add(b);
    }
    private <T> TableColumn<T, String> col(String label, Function<T, String> getter, int width) {
        TableColumn<T, String> c = new TableColumn<>(label);
        c.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        c.setPrefWidth(width); return c;
    }
    private <T> TableView<T> table() {
        TableView<T> t = new TableView<>(); t.getStyleClass().add("data-table");
        t.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        t.setPlaceholder(new Label("No hay registros que mostrar."));
        t.setPrefHeight(430); return t;
    }

    private HBox stat(String title, long amount) {
    	return stat(title, amount, false);
	}

	private HBox stat(String title, long amount, boolean critical) {
    	VBox box = new VBox(6, muted(title), title(Long.toString(amount)));
    	box.getStyleClass().add("stat");

    	if (critical) {
        	box.getStyleClass().add("stat-critical");
    	}

    	HBox.setHgrow(box, Priority.ALWAYS);
    	HBox h = new HBox(box);
    	h.setMaxWidth(Double.MAX_VALUE);
    	HBox.setHgrow(h, Priority.ALWAYS);
    	return h;
	}
  
    private void tickets() {
        if (session == null) { login(); return; }
        try {
            List<Ticket> list = ticketDao.list(session);
            ObservableList<Ticket> items = FXCollections.observableArrayList(list);
            FilteredList<Ticket> filtered = new FilteredList<>(items, x -> true);
            TextField search = field("Título o palabra clave");
            ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Todos", "Pendiente", "En proceso", "Resuelta"));
            status.getSelectionModel().selectFirst();
            ComboBox<String> priority = new ComboBox<>(FXCollections.observableArrayList("Todas", "Baja", "Media", "Alta"));
            priority.getSelectionModel().selectFirst();
            ComboBox<String> category = new ComboBox<>(); category.getItems().add("Todas");
            categoryDao.list().forEach(c -> category.getItems().add(c.name())); category.getSelectionModel().selectFirst();
            Runnable refilter = () -> filtered.setPredicate(t ->
                    t.title().toLowerCase(Locale.ROOT).contains(search.getText().toLowerCase(Locale.ROOT).strip()) &&
                    (status.getValue().equals("Todos") || t.status().equals(status.getValue())) &&
                    (priority.getValue().equals("Todas") || t.priority().equals(priority.getValue())) &&
                    (category.getValue().equals("Todas") || t.category().equals(category.getValue())));
            search.textProperty().addListener((obs, old, val) -> refilter.run());
            status.valueProperty().addListener((obs, old, val) -> refilter.run());
            priority.valueProperty().addListener((obs, old, val) -> refilter.run());
            category.valueProperty().addListener((obs, old, val) -> refilter.run());

            HBox metrics = new HBox(12,
            		stat("Pendientes", list.stream()
            				.filter(t -> t.status().equals("Pendiente")).count()),

            		stat("En proceso", list.stream()
            				.filter(t -> t.status().equals("En proceso")).count()),

            		stat("Resueltas", list.stream()
            				.filter(t -> t.status().equals("Resuelta")).count()),

            		stat("Alta sin resolver", list.stream()
            				.filter(t -> "Alta".equals(t.priority())
            						&& !"Resuelta".equals(t.status()))
            				.count(), true));
            
            HBox filters = new HBox(12, group("Buscar", search), group("Estado", status),
                    group("Prioridad", priority), group("Categoría", category));
            filters.setAlignment(Pos.BOTTOM_LEFT);
            TableView<Ticket> grid = table();
            grid.getColumns().addAll(col("Nº", t -> String.format("%03d", t.id()), 65),
                    col("Incidencia", Ticket::title, 260), col("Categoría", Ticket::category, 110),
                    col("Prioridad", Ticket::priority, 90), col("Estado", Ticket::status, 110));
            if (session.admin()) grid.getColumns().add(col("Usuario", Ticket::userName, 125));
            grid.getColumns().add(col("Creación", t -> FormatoIncidencias.formatearFecha(t.created()), 145));
            grid.setItems(filtered);
            grid.setRowFactory(tv -> {
                TableRow<Ticket> r = new TableRow<>();
                r.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !r.isEmpty()) ticketDetail(r.getItem()); });
                return r;
            });
            HBox actions = actions(button("Ver detalle", () -> {
                if (grid.getSelectionModel().getSelectedItem() != null) ticketDetail(grid.getSelectionModel().getSelectedItem());
                else info("Selecciona una incidencia", "Haz clic sobre una fila para ver sus detalles.");
            }, "secondary"), button("Nueva incidencia", () -> ticketForm(null), "primary"));
            if (session.admin()) {
                actions.getChildren().add(button("Editar selección", () -> {
                    Ticket t = grid.getSelectionModel().getSelectedItem();
                    if (t != null) ticketForm(t); else info("Selecciona una incidencia", "Elige la fila que deseas editar.");
                }, "secondary"));
                actions.getChildren().add(button("Eliminar selección", () -> {
                    Ticket t = grid.getSelectionModel().getSelectedItem();
                    if (t == null || !confirm("¿Eliminar la incidencia #" + t.id() + "? Esta acción no se puede deshacer.")) return;
                    try { ticketDao.delete(session, t.id()); tickets(); }
                    catch (Exception ex) { error("No se pudo eliminar la incidencia", ex); }
                }, "danger"));
            }
            VBox body = new VBox(20, metrics, filters, grid, actions);
            VBox.setVgrow(grid, Priority.ALWAYS);


            display(shell(
            		session.admin() ? "Panel de administración" : "Mis incidencias",
            				FormatoIncidencias.textoContador(list.size()),
            				body,
            				"tickets"
            ));


        } catch (Exception ex) { error("No se pudieron cargar las incidencias", ex); }
    }

    private void ticketDetail(Ticket t) {
        if (!session.admin() && t.userId() != session.id()) {
            error("Acceso denegado", new SecurityException("Solo puedes consultar tus propias incidencias.")); return;
        }
        VBox box = new VBox(13, title(t.title()), muted("Incidencia #" + t.id()),
                group("Usuario", new Label(t.userName())), group("Categoría", new Label(t.category())),
                group("Prioridad", new Label(t.priority())), group("Estado", new Label(t.status())),
                group("Descripción", new Label(t.description())),
                group("Fecha de creación", new Label(FormatoIncidencias.formatearFecha(t.created()))));
        
        box.getStyleClass().add("panel");
        HBox buttons = actions(button("Volver al listado", this::tickets, "secondary"));
        if (session.admin()) buttons.getChildren().add(button("Editar incidencia", () -> ticketForm(t), "primary"));
        VBox body = new VBox(18, box, buttons);
        display(shell("Detalle de incidencia", "Consulta la información de la solicitud.", body, "tickets"));
    }

    private void ticketForm(Ticket existing) {
        if (existing != null && !requireAdmin()) return;
        try {
            TextField name = field("Ej.: No funciona la impresora");
            TextArea description = new TextArea(); description.setPromptText("Explica cuándo ocurre el problema y qué pasos has probado.");
            description.setWrapText(true); description.setPrefRowCount(5);
            ComboBox<Category> category = new ComboBox<>(FXCollections.observableArrayList(categoryDao.list()));
            category.setMaxWidth(Double.MAX_VALUE);
            ComboBox<String> priority = new ComboBox<>(FXCollections.observableArrayList("Baja", "Media", "Alta"));
            priority.getSelectionModel().select("Media"); priority.setMaxWidth(Double.MAX_VALUE);
            ComboBox<String> status = new ComboBox<>(FXCollections.observableArrayList("Pendiente", "En proceso", "Resuelta"));
            status.getSelectionModel().selectFirst(); status.setMaxWidth(Double.MAX_VALUE);
            if (!category.getItems().isEmpty()) category.getSelectionModel().selectFirst();
            if (existing != null) {
                name.setText(existing.title()); description.setText(existing.description());
                category.getItems().stream().filter(c -> c.id() == existing.categoryId()).findFirst().ifPresent(category::setValue);
                priority.setValue(existing.priority()); status.setValue(existing.status());
            }
            VBox inputs = new VBox(15, group("Título", name), group("Categoría", category),
                    group("Prioridad", priority), group("Descripción del problema", description));
            if (existing != null) inputs.getChildren().add(group("Estado", status));
            inputs.getChildren().add(muted("* Los campos son obligatorios. El estado inicial es Pendiente."));
            inputs.getChildren().add(actions(button(existing == null ? "Guardar incidencia" : "Guardar cambios", () -> {
                if (category.getValue() == null) { error("Falta la categoría", new IllegalArgumentException("Selecciona una categoría.")); return; }
                try {
                    if (existing == null) ticketDao.create(session, category.getValue().id(), name.getText(), description.getText(), priority.getValue());
                    else ticketDao.update(session, existing, category.getValue().id(), name.getText(), description.getText(), priority.getValue(), status.getValue());
                    info("Cambios guardados", "La incidencia se ha guardado correctamente en MySQL."); tickets();
                } catch (Exception ex) { error("No se pudo guardar la incidencia", ex); }
            }, "primary"), button("Cancelar", this::tickets, "secondary")));
            inputs.getStyleClass().add("panel");
            VBox content = new VBox(inputs); content.setMaxWidth(760);
            display(shell(existing == null ? "Registrar nueva incidencia" : "Editar incidencia #" + existing.id(),
                    "Completa la información para registrar el problema.", content, existing == null ? "new" : "tickets"));
        } catch (Exception ex) { error("No se pudo abrir el formulario", ex); }
    }

    private void categories() {
        if (!requireAdmin()) return;
        try {
            TableView<Category> grid = table();
            grid.getColumns().addAll(col("ID", c -> String.valueOf(c.id()), 70),
                    col("Nombre", Category::name, 200),
                    col("Descripción", c -> c.description() == null ? "" : c.description(), 420));
            grid.setItems(FXCollections.observableArrayList(categoryDao.list()));
            HBox toolbar = actions(button("Nueva categoría", () -> categoryForm(null), "primary"),
                    button("Editar selección", () -> {
                        Category item = grid.getSelectionModel().getSelectedItem();
                        if (item != null) categoryForm(item);
                        else info("Selecciona una categoría", "Selecciona una fila para editarla.");
                    }, "secondary"),
                    button("Eliminar selección", () -> {
                        Category item = grid.getSelectionModel().getSelectedItem();
                        if (item == null || !confirm("¿Eliminar la categoría «" + item.name() + "»?")) return;
                        try { categoryDao.delete(session, item.id()); categories(); }
                        catch (SQLException ex) { error("No se puede eliminar la categoría", new IllegalArgumentException(
                                "Comprueba que no tenga incidencias asociadas.\n" + ex.getMessage())); }
                        catch (Exception ex) { error("No se pudo eliminar la categoría", ex); }
                    }, "danger"));
            VBox body = new VBox(16, toolbar, grid); VBox.setVgrow(grid, Priority.ALWAYS);
            display(shell("Gestión de categorías", "El administrador puede crear, editar y eliminar categorías sin incidencias.", body, "categories"));
        } catch (Exception ex) { error("No se pudieron cargar las categorías", ex); }
    }

    private void categoryForm(Category original) {
        if (!requireAdmin()) return;
        TextField name = field("Ej.: Hardware");
        TextArea description = new TextArea(); description.setPromptText("Descripción de la categoría");
        description.setPrefRowCount(3);
        if (original != null) { name.setText(original.name()); description.setText(original.description()); }
        VBox form = new VBox(16, group("Nombre", name), group("Descripción", description),
                actions(button("Guardar", () -> {
                    try { categoryDao.save(session, original == null ? null : original.id(), name.getText(), description.getText()); categories(); }
                    catch (Exception ex) { error("No se pudo guardar la categoría", ex); }
                }, "primary"), button("Cancelar", this::categories, "secondary")));
        form.getStyleClass().add("panel"); form.setMaxWidth(680);
        display(shell(original == null ? "Nueva categoría" : "Editar categoría", "Organiza las incidencias por temática.", form, "categories"));
    }

    private void users() {
        if (!requireAdmin()) return;
        try {
            TableView<User> grid = table();
            grid.getColumns().addAll(col("ID", u -> String.valueOf(u.id()), 65),
                    col("Nombre", User::name, 180), col("Correo electrónico", User::email, 240),
                    col("Rol", User::role, 110), col("Estado", u -> u.active() ? "Activo" : "Desactivado", 110));
            grid.setItems(FXCollections.observableArrayList(userDao.list(session)));
            HBox tools = actions(button("Modificar usuario", () -> {
                User u = grid.getSelectionModel().getSelectedItem();
                if (u != null) userForm(u);
                else info("Selecciona un usuario", "Selecciona una fila para editarla.");
            }, "primary"), muted("Las cuentas nuevas se crean desde la pantalla de registro."));
            VBox body = new VBox(16, tools, grid); VBox.setVgrow(grid, Priority.ALWAYS);
            display(shell("Usuarios registrados", "Control de cuentas y permisos de acceso.", body, "users"));
        } catch (Exception ex) { error("No se pudieron cargar los usuarios", ex); }
    }

    private void userForm(User original) {
        if (!requireAdmin()) return;
        TextField name = field("Nombre completo"); name.setText(original.name());
        ComboBox<String> role = new ComboBox<>(FXCollections.observableArrayList("USUARIO", "ADMIN"));
        role.setValue(original.role());
        CheckBox active = new CheckBox("Cuenta activa"); active.setSelected(original.active());
        VBox form = new VBox(15, group("Nombre", name), group("Rol", role), active,
                actions(button("Guardar cambios", () -> {
                    try { userDao.update(session, original.id(), name.getText(), role.getValue(), active.isSelected()); users(); }
                    catch (Exception ex) { error("No se pudieron guardar los cambios", ex); }
                }, "primary"), button("Cancelar", this::users, "secondary")));
        form.getStyleClass().add("panel"); form.setMaxWidth(680);
        display(shell("Modificar usuario", original.email(), form, "users"));
    }
}
