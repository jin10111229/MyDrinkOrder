package com.mycompany.mydrinkorder;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AppFoodOrder extends Application {

    private Drink[] drinks = {
        new Drink(101, "招牌珍珠奶茶", "boba_milk_tea.jpg", 60, "香醇斯里蘭卡紅茶搭配Q彈黑糖珍珠"),
        new Drink(102, "翡翠檸檬綠茶", "lemon_green_tea.jpg", 55, "鮮榨台灣檸檬汁融合茉莉綠茶，酸甜清爽"),
        new Drink(103, "鐵觀音拿鐵", "tieguanyin_latte.jpg", 65, "炭焙鐵觀音茶湯調和濃郁鮮奶，尾韻回甘"),
        new Drink(104, "百香雙響炮", "passion_fruit.jpg", 65, "酸甜百香果搭配珍珠與椰果，口感超豐富"),
        new Drink(105, "四季春青茶", "four_seasons_tea.jpg", 35, "南投高山青茶現萃，自然花香、清甜解膩"),
        new Drink(106, "楊枝甘露", "mango_pomelo.jpg", 80, "愛文芒果冰沙加入葡萄柚果肉與椰奶")
    };

    private ObservableList<OrderItem> cart = FXCollections.observableArrayList();
    private ListView<OrderItem> listView = new ListView<>(cart);

    private TextField displaySum = new TextField("$0");
    private Label lblCount = new Label("共 0 杯");
    private Button btnCheckout = new Button("確認結帳"); // 移到外層，方便即時更新文字 (4)
    private ComboBox<String> cboSugar = new ComboBox<>();
    private ComboBox<String> cboIce = new ComboBox<>();
    private CheckBox chkPearl = new CheckBox("加珍珠 (+$10)");
    private CheckBox chkCoconut = new CheckBox("加椰果 (+$10)");
    private CheckBox chkTakeout = new CheckBox("外帶 (+$0)");
    private CheckBox chkDiscount = new CheckBox("會員折扣 (9折)");

    @Override
    public void start(Stage primaryStage) {
        // --- 右側：飲料菜單區 (GridPane) ---
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(15);
        grid.setVgap(18);
        grid.setAlignment(Pos.CENTER_LEFT);

        for (int i = 0; i < drinks.length; i++) {
            Drink d = drinks[i];

            ImageView imgView = new ImageView();
            try {
                java.io.InputStream is = getClass().getResourceAsStream("/images/" + d.getImageFile());
                if (is != null) {
                    imgView.setImage(new Image(is));
                }
            } catch (Exception e) {
                System.out.println("找不到圖片：" + d.getImageFile());
            }
            imgView.setFitWidth(85);
            imgView.setFitHeight(85);
            imgView.setPreserveRatio(true);

            Label lblName = new Label(d.getName());
            lblName.getStyleClass().add("drink-name");

            Label lblDesc = new Label(d.getDescription());
            lblDesc.getStyleClass().add("drink-desc");
            lblDesc.setWrapText(true);
            lblDesc.setMaxWidth(240);

            VBox infoBox = new VBox(4, lblName, lblDesc);
            infoBox.setAlignment(Pos.CENTER_LEFT);
            infoBox.setMinWidth(240);

            Label lblPrice = new Label("$" + d.getPrice());
            lblPrice.getStyleClass().add("drink-price");
            lblPrice.setMinWidth(45);

            Button btnAdd = new Button("+ 加入");
            btnAdd.getStyleClass().add("btn-qty");

            btnAdd.setOnAction(e -> {
                OrderItem item = new OrderItem(
                        d,
                        cboSugar.getValue(),
                        cboIce.getValue(),
                        chkPearl.isSelected(),
                        chkCoconut.isSelected()
                );
                cart.add(item);
                updateTotal();
                resetOptions();
                listView.getSelectionModel().clearSelection();
            });

            grid.add(imgView, 0, i);
            grid.add(infoBox, 1, i);
            grid.add(lblPrice, 2, i);
            grid.add(btnAdd, 3, i);
        }

        // --- 左側：訂單與選項區 (VBox) ---
        VBox leftPanel = new VBox(8);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(340);
        leftPanel.getStyleClass().add("left-panel");

        listView.setPrefHeight(210);
        listView.setPlaceholder(new Label("目前尚未點餐"));

        // 自動在每一列前面加上「1. 」「2. 」「3. 」編號，刪除時會自動重新編號
        listView.setCellFactory(lv -> new ListCell<OrderItem>() {
            @Override
            protected void updateItem(OrderItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText((getIndex() + 1) + ". " + item.toString());
                }
            }
        });

        // 監聽：點選明細裡的任何一杯時，把它的甜度/冰塊/加料帶入下方選項，方便修改
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem != null) {
                cboSugar.setValue(newItem.getSugar());
                cboIce.setValue(newItem.getIce());
                chkPearl.setSelected(newItem.isAddPearl());
                chkCoconut.setSelected(newItem.isAddCoconut());
            }
        });

        Button btnUpdate = new Button("修改選取品項");
        btnUpdate.setMaxWidth(Double.MAX_VALUE);
        btnUpdate.getStyleClass().add("btn-qty");
        HBox.setHgrow(btnUpdate, Priority.ALWAYS);
        btnUpdate.setOnAction(e -> updateSelectedItem());

        Button btnDelete = new Button("刪除選取品項");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        btnDelete.getStyleClass().add("btn-secondary");
        HBox.setHgrow(btnDelete, Priority.ALWAYS);
        btnDelete.setOnAction(e -> deleteSelectedItem());

        HBox editBox = new HBox(8, btnUpdate, btnDelete);

        displaySum.setEditable(false);
        displaySum.getStyleClass().add("sum-display");

        cboSugar.getItems().setAll("正常糖", "少糖", "半糖", "微糖", "無糖");
        cboSugar.setValue("微糖");
        cboIce.getItems().setAll("正常冰", "少冰", "微冰", "去冰", "熱飲");
        cboIce.setValue("微冰");

        HBox sugarIceBox = new HBox(10, new Label("甜度:"), cboSugar, new Label("冰塊:"), cboIce);
        sugarIceBox.setAlignment(Pos.CENTER_LEFT);

        chkTakeout.setOnAction(e -> updateTotal());
        chkDiscount.setOnAction(e -> updateTotal());

        btnCheckout.setMaxWidth(Double.MAX_VALUE);
        btnCheckout.getStyleClass().add("btn-primary");
        btnCheckout.setOnAction(e -> checkout());

        Button btnClear = new Button("清除重填");
        btnClear.setMaxWidth(Double.MAX_VALUE);
        btnClear.getStyleClass().add("btn-secondary");
        btnClear.setOnAction(e -> resetOrder());

        HBox titleBox = new HBox(10, new Label("點餐明細（點選可修改/刪除）:"), lblCount);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        leftPanel.getChildren().addAll(
                titleBox, listView, editBox,
                new Separator(),
                new Label("客製化選項（加入或修改用）:"), sugarIceBox,
                chkPearl, chkCoconut,
                new Separator(),
                chkTakeout, chkDiscount,
                new Label("總金額:"), displaySum,
                btnCheckout, btnClear
        );

        HBox root = new HBox(10, leftPanel, grid);
        Scene scene = new Scene(root, 910, 680);

        try {
            java.net.URL cssUrl = getClass().getResource("/css/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
        } catch (Exception e) {
            System.out.println("CSS 載入失敗");
        }

        primaryStage.setTitle("好喝茶飲 - JavaFX 點餐系統");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // 修改選取的那一杯
    private void updateSelectedItem() {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            showWarn("請先點選項目", "請在上方「點餐明細」點選你想修改的飲料！");
            return;
        }
        OrderItem oldItem = cart.get(idx);
        OrderItem updated = new OrderItem(
                oldItem.getDrink(),
                cboSugar.getValue(),
                cboIce.getValue(),
                chkPearl.isSelected(),
                chkCoconut.isSelected()
        );
        cart.set(idx, updated);
        updateTotal();
        listView.getSelectionModel().clearSelection();
        resetOptions();
    }

    // 刪除選取的那一杯
    private void deleteSelectedItem() {
        int idx = listView.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            showWarn("請先點選項目", "請在上方「點餐明細」點選你想刪除的飲料！");
            return;
        }
        cart.remove(idx);
        updateTotal();
        resetOptions();
    }

    // 更新總杯數、總金額、ListView 編號與「確認結帳 (N)」按鈕
    private void updateTotal() {
        int subtotal = 0;
        for (OrderItem item : cart) {
            subtotal += item.getItemPrice();
        }

        double finalTotal = subtotal;
        if (chkDiscount.isSelected() && !cart.isEmpty()) {
            finalTotal *= 0.9;
        }

        int count = cart.size();
        lblCount.setText("共 " + count + " 杯");
        displaySum.setText("$" + (int) Math.round(finalTotal));

        // 動態更新「確認結帳」按鈕文字
        if (count > 0) {
            btnCheckout.setText("確認結帳 (" + count + ")");
        } else {
            btnCheckout.setText("確認結帳");
        }

        listView.refresh(); // 確保刪除或修改後 1. 2. 編號即時刷新
    }

    // 重設客製化選項回預設值
    private void resetOptions() {
        cboSugar.setValue("微糖");
        cboIce.setValue("微冰");
        chkPearl.setSelected(false);
        chkCoconut.setSelected(false);
    }

    // 真正把所有狀態清空（包含確認結帳按鈕文字）
    private void resetOrder() {
        cart.clear();
        resetOptions();
        chkTakeout.setSelected(false);
        chkDiscount.setSelected(false);
        lblCount.setText("共 0 杯");
        displaySum.setText("$0");
        btnCheckout.setText("確認結帳");
        listView.refresh();
    }

    // 結帳與錯誤防呆
    private void checkout() {
        if (cart.isEmpty()) {
            showWarn("購物車是空的！", "請至少選擇一杯飲料再按結帳喔。");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("訂單狀態");
        alert.setHeaderText("訂單已送出（共 " + cart.size() + " 杯）");
        alert.setContentText("總金額為 " + displaySum.getText() + "，感謝您的光臨！");
        alert.showAndWait();

        resetOrder();
    }

    private void showWarn(String header, String content) {
        Alert warn = new Alert(Alert.AlertType.WARNING);
        warn.setTitle("提示");
        warn.setHeaderText(header);
        warn.setContentText(content);
        warn.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
