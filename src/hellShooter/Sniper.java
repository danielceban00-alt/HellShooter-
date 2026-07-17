/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hellShooter;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.paint.Color;

/**
 *
 * @author user
 */
public class Sniper extends Weapon {

    public Sniper() {

        super(
                "Sniper",
                5,
                4,
                2,
                0,
                18,
                Color.CYAN,
                "/img/sniper.png"
        );

    }

    @Override
    public List<Projectile> fire(
            double startX,
            double startY,
            double targetX,
            double targetY
    ) {

        List<Projectile> projectiles = new ArrayList<>();

        double differenceX = targetX - startX;
        double differenceY = targetY - startY;

        if (differenceX == 0 && differenceY == 0) {
            return projectiles;
        }

        double angle = Math.atan2(
                differenceY,
                differenceX
        );

        Projectile fastProjectile = new Projectile(
                startX,
                startY,
                angle,
                18,
                5,
                Color.CYAN
        );

        Projectile slowProjectile = new Projectile(
                startX,
                startY,
                angle,
                4,
                20,
                Color.DARKVIOLET
        );

        projectiles.add(fastProjectile);
        projectiles.add(slowProjectile);

        return projectiles;

    }

}
