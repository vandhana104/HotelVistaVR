package com.hotelvista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.beans.property.ReadOnlyStringWrapper;

public class Main extends Application {

    Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        showHome();
    }

    // HOTEL DATA
    static class HotelData {
        int id;
        String name;
        String location;
        double rating;

        HotelData(int id, String name, String location, double rating) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.rating = rating;
        }
    }

    // ROOM DATA
    static class RoomData {
        String type;
        double price;
        String facilities;

        RoomData(String type, double price, String facilities) {
            this.type = type;
            this.price = price;
            this.facilities = facilities;
        }
    }

    // BOOKING DATA
    static class BookingData {
        String bookingId;
        String customerName;
        String email;
        String phone;
        String hotelName;
        String roomType;
        String price;
        String bookingDate;
        String status;

        BookingData(
                String bookingId,
                String customerName,
                String email,
                String phone,
                String hotelName,
                String roomType,
                String price,
                String bookingDate,
                String status) {

            this.bookingId = bookingId;
            this.customerName = customerName;
            this.email = email;
            this.phone = phone;
            this.hotelName = hotelName;
            this.roomType = roomType;
            this.price = price;
            this.bookingDate = bookingDate;
            this.status = status;
        }
    }

    // HOME PAGE
    void showHome() {

        Label title = new Label("HOTELVISTA VR");
        title.setStyle(
            "-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #D8B56D;"
        );

        Label subtitle = new Label(
            "Explore Your Stay Before You Arrive"
        );
        subtitle.setStyle("-fx-font-size: 19px; -fx-text-fill: white;");

        Button explore = new Button("EXPLORE HOTELS");
        styleButton(explore);
        explore.setOnAction(e -> showDashboard());

        VBox root = new VBox(25, title, subtitle, explore);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0D1728, #172943);"
        );

        stage.setTitle("HotelVista VR");
        stage.setScene(new Scene(root, 1000, 650));
        stage.show();
    }

    // LOAD HOTELS FROM MYSQL
    List<HotelData> loadHotels() {

        List<HotelData> hotels = new ArrayList<>();

        String sql =
            "SELECT hotel_id, hotel_name, location, rating FROM hotels";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return hotels;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    hotels.add(new HotelData(
                        rs.getInt("hotel_id"),
                        rs.getString("hotel_name"),
                        rs.getString("location"),
                        rs.getDouble("rating")
                    ));
                }
            }

        } catch (SQLException e) {
            showError("Unable to load hotels: " + e.getMessage());
        }

        return hotels;
    }

    // HOTEL DASHBOARD
    void showDashboard() {

        Label heading = new Label("Discover Luxury Hotels");
        heading.setStyle(
            "-fx-font-size: 30px; -fx-text-fill: #D8B56D; -fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "Choose your perfect stay and explore virtually."
        );
        subtitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        TextField searchField = new TextField();
        searchField.setPromptText("Search hotels...");
        searchField.setMaxWidth(350);

        searchField.setStyle(
            "-fx-font-size: 15px; -fx-padding: 12px 16px;"
            + "-fx-background-color: #F7F8FC; -fx-background-radius: 10;"
            + "-fx-border-color: #D8B56D; -fx-border-radius: 10; -fx-border-width: 1.5;"
        );

        HBox hotelsBox = new HBox(25);
        hotelsBox.setAlignment(Pos.CENTER);

        List<VBox> cards = new ArrayList<>();
        List<HotelData> hotelList = loadHotels();

        for (HotelData hotel : hotelList) {
            VBox card = hotelCard(hotel);
            cards.add(card);
            hotelsBox.getChildren().add(card);
        }

        if (hotelList.isEmpty()) {
            Label empty = new Label("No hotels found in the database.");
            empty.setStyle("-fx-text-fill: white; -fx-font-size: 17px;");
            hotelsBox.getChildren().add(empty);
        }

        searchField.textProperty().addListener(
            (obs, oldValue, newValue) -> {

                String search = newValue.toLowerCase();

                for (VBox card : cards) {
                    String name = (String) card.getUserData();
                    boolean match = name.toLowerCase().contains(search);

                    card.setVisible(match);
                    card.setManaged(match);
                }
            }
        );

        Button back = new Button("BACK");
        styleButton(back);
        back.setOnAction(e -> showHome());

        Button history = new Button("BOOKING HISTORY");
        styleButton(history);
        history.setOnAction(e -> showBookingHistory());

        VBox root = new VBox(
            25, heading, subtitle, searchField,
            hotelsBox, history, back
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(35));
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0D1728, #172943);"
        );

        stage.setScene(new Scene(root, 1100, 700));
    }

    // HOTEL CARD
    VBox hotelCard(HotelData hotel) {

        Label hotelName = new Label(hotel.name);
        hotelName.setStyle(
            "-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #D8B56D;"
        );

        String hotelImageUrl;

        if (hotel.name.equals("Grand Palace Hotel")) {
            hotelImageUrl =
                "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600";
        }
        else if (hotel.name.equals("Royal Paradise Resort")) {
            hotelImageUrl =
                "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=600";
        }
        else {
            hotelImageUrl =
                "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?w=600";
        }

        Image hotelImage = new Image(hotelImageUrl, true);
        ImageView imageView = new ImageView(hotelImage);

        imageView.setFitWidth(250);
        imageView.setFitHeight(130);
        imageView.setPreserveRatio(false);

        Label info = new Label(
            "Luxury Rooms  |  Premium Facilities"
        );
        info.setStyle("-fx-text-fill: #DCE5F2; -fx-font-size: 13px;");

        Label ratingLabel = new Label(
            "Rating: " + hotel.rating +
            "\nLocation: " + hotel.location
        );

        ratingLabel.setStyle(
            "-fx-text-fill: #D8B56D; -fx-font-size: 13px;"
        );

        Button view = new Button("VIEW ROOMS");
        styleButton(view);
        view.setOnAction(e -> showRooms(hotel));

        VBox card = new VBox(
            15, imageView, hotelName, info, ratingLabel, view
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(290);
        card.setPrefHeight(330);
        card.setUserData(hotel.name);

        card.setStyle(
            "-fx-background-color: #1C2C43;"
            + "-fx-background-radius: 18;"
            + "-fx-border-color: rgba(216,181,109,0.28);"
            + "-fx-border-radius: 18; -fx-border-width: 1;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.28), 16, 0.15, 0, 5);"
        );

        return card;
    }

    // LOAD ROOMS FROM MYSQL
    List<RoomData> loadRooms(int hotelId) {

        List<RoomData> rooms = new ArrayList<>();

        String sql =
            "SELECT room_type, price, facilities FROM rooms WHERE hotel_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return rooms;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, hotelId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        rooms.add(new RoomData(
                            rs.getString("room_type"),
                            rs.getDouble("price"),
                            rs.getString("facilities")
                        ));
                    }
                }
            }

        } catch (SQLException e) {
            showError("Unable to load rooms: " + e.getMessage());
        }

        return rooms;
    }
    // ROOM PAGE
    void showRooms(HotelData hotel) {

        Label heading = new Label(hotel.name);
        heading.setStyle(
            "-fx-font-size: 28px; -fx-text-fill: #D8B56D;"
        );

        Label info = new Label("Select your preferred room");
        info.setStyle("-fx-font-size: 17px; -fx-text-fill: white;");

        VBox roomsBox = new VBox(20);
        roomsBox.setAlignment(Pos.CENTER);

        List<RoomData> roomList = loadRooms(hotel.id);

        for (RoomData room : roomList) {

            Button button = new Button(
                room.type + " - ₹" +
                String.format("%.0f", room.price)
            );

            styleButton(button);
            button.setOnAction(e -> showTour(hotel, room));

            roomsBox.getChildren().add(button);
        }

        if (roomList.isEmpty()) {
            Label empty = new Label("No rooms available for this hotel.");
            empty.setStyle("-fx-text-fill: white;");
            roomsBox.getChildren().add(empty);
        }

        Button back = new Button("BACK TO HOTELS");
        styleButton(back);
        back.setOnAction(e -> showDashboard());

        VBox root = new VBox(25, heading, info, roomsBox, back);
        root.setAlignment(Pos.CENTER);
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0D1728, #172943);"
        );

        stage.setScene(new Scene(root, 1000, 650));
    }

    // LOAD SELECTED ROOM DETAILS
    RoomData loadRoomDetails(int hotelId, String roomType) {

        String sql =
            "SELECT room_type, price, facilities FROM rooms " +
            "WHERE hotel_id=? AND room_type=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, hotelId);
                ps.setString(2, roomType);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return new RoomData(
                            rs.getString("room_type"),
                            rs.getDouble("price"),
                            rs.getString("facilities")
                        );
                    }
                }
            }

        } catch (SQLException e) {
            showError("Unable to load room details: " + e.getMessage());
        }

        return null;
    }

    // VIRTUAL ROOM TOUR
    void showTour(HotelData hotel, RoomData selectedRoom) {

        RoomData room = loadRoomDetails(hotel.id, selectedRoom.type);

        if (room == null) {
            showError("Room details could not be loaded.");
            return;
        }

        Label heading = new Label("VIRTUAL ROOM TOUR");
        heading.setStyle(
            "-fx-font-size: 30px; -fx-text-fill: #D8B56D;"
        );

        Label tourInfo = new Label(
            "Explore your selected room before booking"
        );
        tourInfo.setStyle(
            "-fx-font-size: 16px; -fx-text-fill: #D8B56D;"
        );

        Label details = new Label(hotel.name + "\n" + room.type);
        details.setStyle(
            "-fx-font-size: 20px; -fx-text-fill: white;"
        );

        String price =
            "₹" + String.format("%,.0f", room.price) + " / night";

        Label priceLabel = new Label("Room Price: " + price);
        priceLabel.setStyle(
            "-fx-font-size: 20px; -fx-font-weight: bold; " +
            "-fx-text-fill: #D8B56D;"
        );

        // ROOM IMAGES
        String imageUrl;

        if (hotel.name.equals("Grand Palace Hotel")) {

            if (room.type.equals("Standard Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1611892440504-42a792e24d32?w=1000";
            }
            else if (room.type.equals("Deluxe Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1590490360182-c33d57733427?w=1000";
            }
            else {
                imageUrl =
                    "https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=1000";
            }
        }
        else if (hotel.name.equals("Royal Paradise Resort")) {

            if (room.type.equals("Standard Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=1000";
            }
            else if (room.type.equals("Deluxe Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1582719508461-905c673771fd?w=1000";
            }
            else {
                imageUrl =
                    "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?w=1000";
            }
        }
        else {

            if (room.type.equals("Standard Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=1000";
            }
            else if (room.type.equals("Deluxe Room")) {
                imageUrl =
                    "https://images.unsplash.com/photo-1596436889106-be35e843f974?w=1000";
            }
            else {
                imageUrl =
                    "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?w=1000";
            }
        }

        Image image = new Image(imageUrl, true);
        ImageView roomImage = new ImageView(image);

        roomImage.setFitWidth(600);
        roomImage.setFitHeight(300);
        roomImage.setPreserveRatio(true);

        Label facilities = new Label(room.facilities);
        facilities.setStyle(
            "-fx-font-size: 15px; -fx-text-fill: white;"
        );

        // BOOKING BUTTON
        Button book = new Button("BOOK THIS ROOM");
        styleButton(book);

        book.setOnAction(e -> {

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Customer Details");
            dialog.setHeaderText("Enter Your Booking Details");

            TextField nameField = new TextField();
            nameField.setPromptText("Enter your name");

            TextField emailField = new TextField();
            emailField.setPromptText("Enter your email");

            TextField phoneField = new TextField();
            phoneField.setPromptText("Enter your phone number");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(12);
            grid.setPadding(new Insets(20));

            grid.add(new Label("Name:"), 0, 0);
            grid.add(nameField, 1, 0);

            grid.add(new Label("Email:"), 0, 1);
            grid.add(emailField, 1, 1);

            grid.add(new Label("Phone:"), 0, 2);
            grid.add(phoneField, 1, 2);

            dialog.getDialogPane().setContent(grid);

            dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
            );

            dialog.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {

                    String customerName = nameField.getText().trim();
                    String email = emailField.getText().trim();
                    String phone = phoneField.getText().trim();

                    if (customerName.isEmpty() ||
                        email.isEmpty() ||
                        phone.isEmpty()) {

                        showError("Please fill in all customer details!");
                        return;
                    }

                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("HotelVista VR Booking");
                    alert.setHeaderText("Booking Confirmation");

                    alert.setContentText(
                        "Customer: " + customerName +
                        "\nEmail: " + email +
                        "\nPhone: " + phone +
                        "\nHotel: " + hotel.name +
                        "\nRoom: " + room.type +
                        "\nPrice: " + price +
                        "\n\nDo you want to confirm your booking?"
                    );

                    alert.showAndWait().ifPresent(answer -> {

                        if (answer == ButtonType.OK) {
                            saveBooking(
                                hotel, room,
                                customerName, email, phone
                            );
                        }
                    });
                }
            });
        });

        // 360° ROOM EXPLORATION BUTTON
        Button explore360 = new Button("EXPLORE 360° ROOM");
        styleButton(explore360);
        explore360.setOnAction(e -> show360Viewer(hotel, room));

        HBox actionButtons = new HBox(16, explore360, book);
        actionButtons.setAlignment(Pos.CENTER);

        Button back = new Button("BACK TO ROOMS");
        styleButton(back);
        back.setOnAction(e -> showRooms(hotel));

        VBox root = new VBox(
            15, heading, tourInfo, details, roomImage,
            priceLabel, facilities, actionButtons, back
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0D1728, #172943);"
        );

        stage.setScene(new Scene(root, 1000, 750));
    }

    // 360-DEGREE VIRTUAL ROOM VIEWER
    void show360Viewer(HotelData hotel, RoomData room) {

        PanoramaViewer viewer = new PanoramaViewer();

        stage.setScene(viewer.createScene(
            hotel.name,
            room.type,
            this::styleButton,
            () -> showTour(hotel, room)
        ));
    }
    // SAVE BOOKING INTO MYSQL
    void saveBooking(
            HotelData hotel,
            RoomData room,
            String customerName,
            String email,
            String phone) {

        String sql = "INSERT INTO bookings "
                + "(hotel_id, hotel_name, room_type, price, customer_name, email, phone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, hotel.id);
                ps.setString(2, hotel.name);
                ps.setString(3, room.type);
                ps.setDouble(4, room.price);
                ps.setString(5, customerName);
                ps.setString(6, email);
                ps.setString(7, phone);

                int result = ps.executeUpdate();

                if (result > 0) {

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {

                            int bookingId = rs.getInt(1);

                            Alert success = new Alert(
                                Alert.AlertType.INFORMATION
                            );

                            success.setTitle("HotelVista VR");
                            success.setHeaderText("Booking Confirmed!");

                            success.setContentText(
                                "Booking ID: " + bookingId
                                + "\nCustomer: " + customerName
                                + "\nEmail: " + email
                                + "\nPhone: " + phone
                                + "\nHotel: " + hotel.name
                                + "\nRoom: " + room.type
                                + "\nPrice: ₹" + room.price
                                + "\n\nYour booking has been saved successfully!"
                            );

                            success.showAndWait();
                        }
                    }
                }
            }

        } catch (SQLException e) {
            showError("Booking could not be saved: " + e.getMessage());
        }
    }

    // BOOKING HISTORY PAGE
    void showBookingHistory() {

        Label heading = new Label("MY BOOKING HISTORY");

        heading.setStyle(
            "-fx-font-size: 30px; -fx-text-fill: #D8B56D; -fx-font-weight: bold;"
        );

        TableView<BookingData> table = new TableView<>();

        TableColumn<BookingData, String> idColumn =
            new TableColumn<>("Booking ID");

        idColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().bookingId)
        );

        TableColumn<BookingData, String> customerColumn =
            new TableColumn<>("Customer Name");

        customerColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().customerName)
        );

        TableColumn<BookingData, String> emailColumn =
            new TableColumn<>("Email");

        emailColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().email)
        );

        TableColumn<BookingData, String> phoneColumn =
            new TableColumn<>("Phone");

        phoneColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().phone)
        );

        TableColumn<BookingData, String> hotelColumn =
            new TableColumn<>("Hotel Name");

        hotelColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().hotelName)
        );

        TableColumn<BookingData, String> roomColumn =
            new TableColumn<>("Room Type");

        roomColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().roomType)
        );

        TableColumn<BookingData, String> priceColumn =
            new TableColumn<>("Price");

        priceColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().price)
        );

        TableColumn<BookingData, String> dateColumn =
            new TableColumn<>("Booking Date");

        dateColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().bookingDate)
        );

        TableColumn<BookingData, String> statusColumn =
            new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(data.getValue().status)
        );

        table.getColumns().addAll(
            idColumn, customerColumn, emailColumn, phoneColumn,
            hotelColumn, roomColumn, priceColumn, dateColumn, statusColumn
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(500);
        table.setMinWidth(1200);
        table.setStyle("-fx-font-size: 13px;");

        heading.setStyle(
            "-fx-font-size: 30px;" +
            "-fx-text-fill: #D8B56D;" +
            "-fx-font-weight: bold;"
        );

        String sql =
            "SELECT booking_id, customer_name, email, phone, " +
            "hotel_name, room_type, price, booking_date, status " +
            "FROM bookings ORDER BY booking_id DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    table.getItems().add(new BookingData(
                        String.valueOf(rs.getInt("booking_id")),
                        rs.getString("customer_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("hotel_name"),
                        rs.getString("room_type"),
                        "₹" + String.format("%.0f", rs.getDouble("price")),
                        rs.getTimestamp("booking_date").toString(),
                        rs.getString("status")
                    ));
                }
            }

        } catch (SQLException e) {
            showError("Unable to load booking history: " + e.getMessage());
        }

        table.setPlaceholder(new Label("No bookings found."));

        Button back = new Button("BACK TO HOTELS");
        styleButton(back);
        back.setOnAction(e -> showDashboard());

        Button cancel = new Button("CANCEL SELECTED BOOKING");
        styleButton(cancel);

        cancel.setOnAction(e -> {

            BookingData selected =
                table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showError("Please select a booking first!");
                return;
            }

            if ("CANCELLED".equalsIgnoreCase(selected.status)) {
                showError("This booking is already cancelled!");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Cancel Booking");
            confirm.setHeaderText("Confirm Cancellation");

            confirm.setContentText(
                "Are you sure you want to cancel Booking ID: "
                + selected.bookingId + "?"
            );

            confirm.showAndWait().ifPresent(response -> {

                if (response == ButtonType.OK) {
                    cancelBooking(selected.bookingId);
                    showBookingHistory();
                }
            });
        });

        VBox root = new VBox(20, heading, table, cancel, back);

        root.setMaxWidth(1250);
        root.setFillWidth(true);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        root.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0D1728, #172943);"
        );

        stage.setScene(new Scene(root, 1300, 750));
    }

    // CANCEL BOOKING
    void cancelBooking(String bookingId) {

        String sql = "UPDATE bookings SET status=? " +
                     "WHERE booking_id=? AND status=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showError("Database connection failed!");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "CANCELLED");
                ps.setString(2, bookingId);
                ps.setString(3, "CONFIRMED");

                int result = ps.executeUpdate();

                if (result > 0) {

                    Alert success = new Alert(Alert.AlertType.INFORMATION);

                    success.setTitle("HotelVista VR");
                    success.setHeaderText("Booking Cancelled");

                    success.setContentText(
                        "Booking ID: " + bookingId +
                        "\nYour booking has been cancelled successfully."
                    );

                    success.showAndWait();

                } else {
                    showError(
                        "This booking is already cancelled or could not be found."
                    );
                }
            }

        } catch (SQLException e) {
            showError("Cancellation failed: " + e.getMessage());
        }
    }

    // BUTTON STYLE
    void styleButton(Button button) {

        button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #E8C982, #D4AC5F);" +
            "-fx-text-fill: #101B2D;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 13 26;" +
            "-fx-background-radius: 10;" +
            "-fx-border-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.22), 8, 0.12, 0, 3);"
        );

        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: #F0D99F;" +
            "-fx-text-fill: #101B2D;" +
            "-fx-font-size: 14px; -fx-font-weight: bold;" +
            "-fx-padding: 13 26; -fx-background-radius: 10;" +
            "-fx-cursor: hand;"
        ));

        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #E8C982, #D4AC5F);" +
            "-fx-text-fill: #101B2D;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 13 26;" +
            "-fx-background-radius: 10;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.22), 8, 0.12, 0, 3);"
        ));
    }

    // ERROR MESSAGE
    void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("HotelVista VR");
        alert.setHeaderText("Database Error");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
    