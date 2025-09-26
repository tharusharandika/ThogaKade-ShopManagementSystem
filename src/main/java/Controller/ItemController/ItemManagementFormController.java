package Controller.ItemController;

import Model.Item;
import com.jfoenix.controls.JFXButton;
import com.jfoenix.controls.JFXTextArea;
import com.jfoenix.controls.JFXTextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class ItemManagementFormController implements Initializable {

    ObservableList<Item> items = FXCollections.observableArrayList();

    Stage dashboard = new Stage();

    @FXML
    private JFXButton btnAddItem;

    @FXML
    private JFXButton btnBackToDashboard;

    @FXML
    private JFXButton btnDeleteItem;

    @FXML
    private JFXButton btnUpdateItem;

    @FXML
    private TableColumn<?, ?> colDescription;

    @FXML
    private TableColumn<?, ?> colItemCode;

    @FXML
    private TableColumn<?, ?> colPackSize;

    @FXML
    private TableColumn<?, ?> colQuantity;

    @FXML
    private TableColumn<?, ?> colUnitPrice;

    @FXML
    private Label lblDescription;

    @FXML
    private Label lblItemCode;

    @FXML
    private Label lblItemManagementSystem;

    @FXML
    private Label lblPackSize;

    @FXML
    private Label lblQuantity;

    @FXML
    private Label lblUnitPrize;

    @FXML
    private TableView<Item> tblItems;

    @FXML
    private JFXTextArea txtDescription;

    @FXML
    private JFXTextField txtItemCode;

    @FXML
    private JFXTextField txtPackSize;

    @FXML
    private JFXTextField txtQuantity;

    @FXML
    private JFXTextField txtUnitPrize;

    @FXML
    void btnAddItemOnAction(ActionEvent event) {
        String itemCode = txtItemCode.getText();
        String description = txtDescription.getText();
        String packSize = txtPackSize.getText();
        double unitPrice = Double.parseDouble(txtUnitPrize.getText());
        String quantity = txtQuantity.getText();

        String SQL = "INSERT INTO item(ItemCode, Description, PackSize, UnitPrice, QtyOnHand) VALUES(?,?,?,?,?);";

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/thogakade","root","1821580");
            PreparedStatement preparedStatement = connection.prepareStatement(SQL);

            preparedStatement.setObject(1,itemCode);
            preparedStatement.setObject(2,description);
            preparedStatement.setObject(3,packSize);
            preparedStatement.setObject(4,unitPrice);
            preparedStatement.setObject(5,quantity);

            preparedStatement.executeUpdate();

            loadItemDetails();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        clear();
    }

    @FXML
    void btnBackToDashboardOnAction(ActionEvent event) {
        try {
            dashboard.setScene(new Scene(FXMLLoader.load(getClass().getResource("/View/Dashboard.fxml"))));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        dashboard.setResizable(false);
        dashboard.show();
    }

    @FXML
    void btnDeleteItemOnAction(ActionEvent event) {
        String itemCode = txtItemCode.getText();

        String SQL = "DELETE FROM item WHERE ItemCode = ?;";

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/thogakade","root","1821580");
            PreparedStatement preparedStatement = connection.prepareStatement(SQL);
            preparedStatement.setObject(1, itemCode);

            preparedStatement.executeUpdate();

            loadItemDetails();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        clear();

    }

    @FXML
    void btnUpdateItemOnAction(ActionEvent event) {
        String itemCode = txtItemCode.getText();
        String description = txtDescription.getText();
        String packSize = txtPackSize.getText();
        double unitPrice = Double.parseDouble(txtUnitPrize.getText());
        int quantity = Integer.parseInt(txtQuantity.getText());

        String SQL = "UPDATE item SET Description = ?, PackSize = ?, UnitPrice = ?, QtyOnHand = ? WHERE ItemCode = ?;";

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/thogakade","root","1821580");
            PreparedStatement preparedStatement = connection.prepareStatement(SQL);

            preparedStatement.setObject(1,description);
            preparedStatement.setObject(2,packSize);
            preparedStatement.setObject(3,unitPrice);
            preparedStatement.setObject(4,quantity);
            preparedStatement.setObject(5,itemCode);

            preparedStatement.executeUpdate();

            loadItemDetails();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        clear();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPackSize.setCellValueFactory(new PropertyValueFactory<>("packSize"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        tblItems.setItems(loadItemDetails());

        tblItems.getSelectionModel().selectedItemProperty().addListener((observableValue, oldValue, newValue) -> {
            if (newValue != null){
                txtItemCode.setText(newValue.getItemCode());
                txtDescription.setText(newValue.getDescription());
                txtPackSize.setText(newValue.getPackSize());
                txtUnitPrize.setText(String.valueOf(Double.valueOf(newValue.getUnitPrice())));
                txtQuantity.setText(String.valueOf(newValue.getQuantity()));
            }
        });

    }

    private void clear(){
        txtItemCode.setText(null);
        txtDescription.setText(null);
        txtPackSize.setText(null);
        txtUnitPrize.setText(null);
        txtQuantity.setText(null);
    }

    private ObservableList<Item> loadItemDetails(){

        items.clear();

        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/thogakade","root","1821580");
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM item;");
            ResultSet resultSet = preparedStatement.executeQuery();

            while(resultSet.next()){
                items.add(new Item(
                                resultSet.getString("ItemCode"),
                                resultSet.getString("Description"),
                                resultSet.getString("PackSize"),
                                resultSet.getDouble("UnitPrice"),
                                resultSet.getInt("QtyOnHand")
                        )
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return items;
    }

}
