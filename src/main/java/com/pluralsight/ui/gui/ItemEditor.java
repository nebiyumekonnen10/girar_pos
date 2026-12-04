package com.pluralsight.ui.gui;

import com.pluralsight.model.*;
import com.pluralsight.model.MenuItem;
import com.pluralsight.service.PricingService;
import javafx.beans.value.ObservableValue;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class ItemEditor {

    private final Window owner;
    private final PricingConfig pricing;
    private final PricingService pricingService;

    public ItemEditor(Window owner, PricingConfig pricing, PricingService pricingService) {
        this.owner = owner;
        this.pricing = pricing;
        this.pricingService = pricingService;
    }

    public Optional<OrderLine> platter(Platter initial, int quantity) {
        EditorForm form = new EditorForm("Customize " + initial.getName(), quantity);
        ObjectProperty<Size> sizes = new SimpleObjectProperty<>(initial.getSize());
        ObjectProperty<Preparation> preparations = new SimpleObjectProperty<>(initial.getPreparation());
        form.fixed.getChildren().addAll(new Label("Size"),
                selectionButtons(Size.values(), sizes,
                        size -> size.getDisplayName() + "  $" + pricing.getBasePrice(size)),
                new Label("Preparation"), selectionButtons(Preparation.values(), preparations,
                        Preparation::getDisplayName));

        List<IngredientChoice> options = new ArrayList<>();
        VBox left = new VBox(8);
        VBox right = new VBox(8);
        GridPane groups = new GridPane();
        groups.setHgap(10);
        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        ColumnConstraints otherHalf = new ColumnConstraints();
        otherHalf.setPercentWidth(50);
        groups.getColumnConstraints().addAll(half, otherHalf);
        groups.add(left, 0, 0);
        groups.add(right, 1, 0);
        for (ToppingCategory category : ToppingCategory.values()) {
            VBox section = new VBox(4);
            section.getStyleClass().add("ingredient-group");
            section.getChildren().add(UiSupport.heading(category.getDisplayName()));
            for (Ingredient ingredient : Ingredient.values()) {
                if (ingredient.getCategory() != category) continue;
                if (initial.getType() == PlatterType.VEGETARIAN
                        && !ingredient.isFastingFriendly()) continue;
                IngredientChoice choice = new IngredientChoice(ingredient,
                        findTopping(initial, ingredient), sizes.get());
                options.add(choice);
                section.getChildren().add(choice.row);
                form.watch(choice.selected.selectedProperty());
                form.watch(choice.extra.selectedProperty());
            }
            if (section.getChildren().size() > 1) {
                if (category == ToppingCategory.MEAT || category == ToppingCategory.PREMIUM
                        || category == ToppingCategory.INCLUDED_SIDE) left.getChildren().add(section);
                else right.getChildren().add(section);
            }
        }
        form.body.getChildren().add(groups);
        form.wide = true;
        sizes.addListener((observable, oldValue, newValue) -> {
            for (IngredientChoice choice : options) {
                choice.updatePrice(newValue);
            }
            form.refresh();
        });
        form.watch(preparations);

        // Build a new platter from the current selections
        return form.show(() -> new Platter(initial.getType(), sizes.get(),
                selectedToppings(options), preparations.get()));
    }

    private Topping findTopping(Platter platter, Ingredient ingredient) {
        for (Topping topping : platter.getToppings()) {
            if (topping.getIngredient() == ingredient) {
                return topping;
            }
        }
        return null;
    }

    private List<Topping> selectedToppings(List<IngredientChoice> options) {
        List<Topping> toppings = new ArrayList<>();
        for (IngredientChoice choice : options) {
            if (choice.selected.isSelected()) {
                toppings.add(new Topping(choice.ingredient, choice.extra.isSelected()));
            }
        }
        return toppings;
    }

    public Optional<OrderLine> drink(Drink initial, int quantity) {
        EditorForm form = new EditorForm("Choose drink", quantity);
        ChoiceBox<DrinkFlavor> flavors = choices(DrinkFlavor.values(),
                initial.getFlavor(), DrinkFlavor::getDisplayName);
        ChoiceBox<Size> sizes = choices(Size.values(), initial.getSize(),
                size -> size.getDisplayName() + " - $" + pricing.getDrinkPrice(size));
        form.body.getChildren().addAll(new Label("Flavor"), flavors,
                new Label("Size"), sizes);
        form.watch(flavors.valueProperty());
        form.watch(sizes.valueProperty());
        return form.show(() -> new Drink(flavors.getValue(), sizes.getValue()));
    }

    public Optional<OrderLine> side(Side initial, int quantity) {
        EditorForm form = new EditorForm("Choose side", quantity);
        ChoiceBox<SideType> sides = choices(SideType.values(), initial.getType(),
                type -> type.getDisplayName() + " - $" + pricing.getSidePrice(type));
        form.body.getChildren().addAll(new Label("Side"), sides);
        form.watch(sides.valueProperty());
        return form.show(() -> new Side(sides.getValue()));
    }

    public Optional<OrderLine> edit(OrderLine line) {
        MenuItem item = line.getItem();
        if (item instanceof Platter) {
            return platter((Platter) item, line.getQuantity());
        }
        if (item instanceof Drink) {
            return drink((Drink) item, line.getQuantity());
        }
        if (item instanceof Side) {
            return side((Side) item, line.getQuantity());
        }
        throw new IllegalArgumentException("Unsupported menu item");
    }

    private <T> HBox selectionButtons(T[] values, ObjectProperty<T> selected,
                                       Function<T, String> display) {
        HBox row = new HBox(6);
        ToggleGroup group = new ToggleGroup();
        for (T value : values) {
            ToggleButton button = new ToggleButton(display.apply(value));
            button.setToggleGroup(group);
            button.getStyleClass().add("selection-button");
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
            button.setSelected(value.equals(selected.get()));
            button.setOnAction(event -> {
                button.setSelected(true);
                selected.set(value);
            });
            row.getChildren().add(button);
        }
        return row;
    }

    private <T> ChoiceBox<T> choices(T[] values, T initial, Function<T, String> display) {
        ChoiceBox<T> box = new ChoiceBox<>();
        box.getItems().addAll(values);
        box.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : display.apply(value);
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        });
        box.setValue(initial);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    // Keep the ingredient prices and extra portion controls together
    private class IngredientChoice {
        private final Ingredient ingredient;
        private final CheckBox selected;
        private final CheckBox extra = new CheckBox();
        private final HBox row;

        IngredientChoice(Ingredient ingredient, Topping topping, Size size) {
            this.ingredient = ingredient;
            selected = new CheckBox();
            selected.setSelected(topping != null);
            extra.setSelected(topping != null && topping.isExtra());

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            row = new HBox(5, selected, spacer, extra);
            row.getStyleClass().add("ingredient-row");
            boolean allowed = ingredient.getCategory() != ToppingCategory.CONDIMENT
                    && ingredient.getCategory() != ToppingCategory.INCLUDED_SIDE;
            extra.setVisible(allowed);
            extra.setManaged(allowed);
            extra.disableProperty().bind(selected.selectedProperty().not());
            selected.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue) {
                    extra.setSelected(false);
                }
            });
            updatePrice(size);
        }

        void updatePrice(Size size) {
            BigDecimal standard = new BigDecimal("0.00");
            BigDecimal additional = new BigDecimal("0.00");
            switch (ingredient.getCategory()) {
                case MEAT:
                    standard = pricing.getMeatPrice(size);
                    additional = pricing.getExtraMeatPrice(size);
                    break;
                case PREMIUM:
                    standard = pricing.getPremiumPrice(size);
                    additional = pricing.getExtraPremiumPrice(size);
                    break;
                default:
                    break;
            }
            selected.setText(ingredient.getDisplayName() + "  $" + standard);
            extra.setText("Extra +$" + additional);
        }
    }

    // Reuse quantity, pricing and confirmation for each item type
    private class EditorForm {
        private final Dialog<OrderLine> dialog = new Dialog<>();
        private final VBox body = new VBox(8);
        private final VBox fixed = new VBox(5);
        private boolean wide;
        private final Spinner<Integer> quantity;
        private final Label total = new Label();
        private Supplier<MenuItem> builder;

        EditorForm(String title, int initialQuantity) {
            dialog.setTitle(title);
            dialog.setHeaderText(null);
            dialog.setResizable(true);
            quantity = new Spinner<>(1, 99, initialQuantity);
            quantity.setEditable(false);
            total.getStyleClass().add("total");
            watch(quantity.valueProperty());
        }

        void watch(ObservableValue<?> value) {
            value.addListener((observable, oldValue, newValue) -> refresh());
        }

        void refresh() {
            if (builder != null) {
                MenuItem item = builder.get();
                BigDecimal unit = item.calculatePrice(pricing);
                BigDecimal subtotal = pricingService.calculateLineTotal(
                        new OrderLine(item, quantity.getValue()));
                total.setText("Unit $" + unit + "   |   Subtotal $" + subtotal);
            }
        }

        Optional<OrderLine> show(Supplier<MenuItem> builder) {
            this.builder = builder;
            body.setPadding(new Insets(10));
            ScrollPane scroll = new ScrollPane(body);
            scroll.setFitToWidth(true);
            scroll.setPrefViewportHeight(wide ? 365 : 150);
            scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            HBox amount = new HBox(10, new Label("Quantity"), quantity);
            VBox content = new VBox(8);
            if (!fixed.getChildren().isEmpty()) content.getChildren().add(fixed);
            content.getChildren().addAll(scroll, amount, total);
            content.setPrefWidth(wide ? 850 : 440);
            VBox.setVgrow(scroll, Priority.ALWAYS);
            dialog.getDialogPane().setContent(content);
            ButtonType save = new ButtonType("Apply", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
            dialog.setResultConverter(button -> {
                if (button == save) {
                    return new OrderLine(builder.get(), quantity.getValue());
                }
                return null;
            });
            UiSupport.style(dialog, owner);
            refresh();
            return dialog.showAndWait();
        }
    }
}
