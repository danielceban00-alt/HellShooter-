/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hellShooter;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Projectile {

    private final Circle shape;

    private final double directionX;
    private final double directionY;

    private final double speed;
    private final int damage;

    public Projectile(
            double startX,
            double startY,
            double angle,
            double speed,
            int damage,
            Color color
    ) {
        this.speed = speed;
        this.damage = damage;

        directionX = Math.cos(angle);
        directionY = Math.sin(angle);

        shape = new Circle(5);
        shape.setFill(color);
        shape.setLayoutX(startX);
        shape.setLayoutY(startY);
    }

    public void move() {

        shape.setLayoutX(
                shape.getLayoutX() + directionX * speed
        );

        shape.setLayoutY(
                shape.getLayoutY() + directionY * speed
        );
    }

    public Circle getShape() {
        return shape;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isOutsideScreen(
            double screenWidth,
            double screenHeight
    ) {
        return shape.getLayoutX() < -20
                || shape.getLayoutX() > screenWidth + 20
                || shape.getLayoutY() < -20
                || shape.getLayoutY() > screenHeight + 20;
    }
}
