/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hellShooter;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;

public class Weapon {

    private final String name;
    private final int damage;
    private final double cooldown;
    private final int bulletsPerShot;
    private final double spreadDegrees;
    private final double bulletSpeed;
    private final Color bulletColor;
    private final String iconPath;

    public Weapon(
            String name,
            int damage,
            double cooldown,
            int bulletsPerShot,
            double spreadDegrees,
            double bulletSpeed,
            Color bulletColor,
            String iconPath
    ) {
        this.name = name;
        this.damage = damage;
        this.cooldown = cooldown;
        this.bulletsPerShot = bulletsPerShot;
        this.spreadDegrees = spreadDegrees;
        this.bulletSpeed = bulletSpeed;
        this.bulletColor = bulletColor;
        this.iconPath = iconPath;
    }

    public List<Projectile> fire(
            double startX,
            double startY,
            double targetX,
            double targetY
    ) {
        List<Projectile> createdProjectiles = new ArrayList<>();

        double differenceX = targetX - startX;
        double differenceY = targetY - startY;

        if (differenceX == 0 && differenceY == 0) {
            return createdProjectiles;
        }

        double baseAngle = Math.atan2(
                differenceY,
                differenceX
        );

        double middle = (bulletsPerShot - 1) / 2.0;

        for (int i = 0; i < bulletsPerShot; i++) {

            double offsetDegrees
                    = (i - middle) * spreadDegrees;

            double finalAngle
                    = baseAngle
                    + Math.toRadians(offsetDegrees);

            Projectile projectile = new Projectile(
                    startX,
                    startY,
                    finalAngle,
                    bulletSpeed,
                    damage,
                    bulletColor
            );

            createdProjectiles.add(projectile);
        }

        return createdProjectiles;
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public double getCooldown() {
        return cooldown;
    }

    public int getBulletsPerShot() {
        return bulletsPerShot;
    }

    public double getSpreadDegrees() {
        return spreadDegrees;
    }

    public double getBulletSpeed() {
        return bulletSpeed;
    }

    public Color getBulletColor() {
        return bulletColor;
    }

    public String getIconPath() {
        return iconPath;
    }
}
