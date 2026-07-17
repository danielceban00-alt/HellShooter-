/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package hellShooter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 *
 * @author user
 */
public class TheMainGameEngine extends Application {

    private Scene scene;
    private Pane root;

    private boolean enemyA = true;
    private boolean playerA = true;

    private boolean wasShot = false;

    private boolean canShoot = true;
    private boolean EcanShoot = true;

    private double bulletRotation = 0;

    private Circle player;
    private Rectangle enemy;

    private int enemyHP = 30;
    private int playerHP = 100;

    private Timeline healFactor;

    private final double dis = 3;

    private boolean ghostmod = false;

    private boolean wasTouching = false;

    private final ArrayList<Projectile> playerProjectiles
            = new ArrayList<>();
    private ArrayList<double[]> Edir = new ArrayList();
    private ArrayList<Circle> Ebullets = new ArrayList<>();
    private final ArrayList<Weapon> weapons = new ArrayList<>();

    private int currentWeaponIndex = 0;
    private Weapon currentWeapon;

    private Text weaponNameText;
    private ImageView weaponIcon;

    private Set<KeyCode> k = new HashSet();

    private double mx;
    private double my;

    private double px;
    private double py;

    private Timeline playerCooldownTimeline;

    private Media background;

    private Text tcd;

    private AudioClip playerShot;
    private AudioClip enemyShot;
    private AudioClip respawn;
    private AudioClip respawn2;
    private AudioClip dead2;

    private boolean gcd = false;
    private int gcdsl = 0;
    private int gsl = 6;
    private Text Tghost;
    private Timeline ghostTimer;

    private double enemyDX = 2;
    private double enemyDY = 2;
    private double enemyRotation = 0.02;

    private int enemyTurnTimer = 0;

    private Text t;
    private Button revive;
    private Text t2;
    private Rectangle overlay;
    private Button revivePlayer;
    private Text dead;

    private static final int PW = 500;
    private static final int PH = 500;

    @Override
    public void start(Stage primaryStage) {

        GUI();//now only important stuff in Start
        GameLoop();//important game loop

        primaryStage.setTitle("Training");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void GameLoop() {

        AnimationTimer loop = new AnimationTimer() {
            public void handle(long now) {

                adjust();
                //adjust screen walls

                GhostMode();
                movePlayer();
                checkCollision();
                bulletCol();
                HPnDeathSystem();
                //player mechanics

                enemyShoot();
                moveEnemyBullets();
                moveEnemy();
                enemyDeath();
                //enemy mechanics

            }

        };
        loop.start();

    }

    private void GUI() {

        root = new Pane();
        scene = new Scene(root, PW, PH);

        createWeapons();
        createWeaponUI();

        background = new Media(getClass().getResource("/sounds/background").toExternalForm());

        MediaPlayer m = new MediaPlayer(background);
        m.setVolume(0.6);
        m.setCycleCount(MediaPlayer.INDEFINITE);
        m.play();

        playerShot = new AudioClip(getClass().getResource("/sounds/playerShoot").toExternalForm());
        enemyShot = new AudioClip(getClass().getResource("/sounds/enemyLaser").toExternalForm());
        respawn2 = new AudioClip(getClass().getResource("/sounds/revive").toExternalForm());
        respawn = new AudioClip(getClass().getResource("/sounds/re").toExternalForm());
        dead2 = new AudioClip(getClass().getResource("/sounds/dead").toExternalForm());
        respawn.setVolume(1);

        player = new Circle(20);
        player.setLayoutX(PW / 2);
        player.setLayoutY(PH / 2);
        player.setFill(Color.BLUE);
        root.getChildren().add(player);

        scene.setOnMouseMoved(e -> {
            mx = e.getX();
            my = e.getY();

        });

        tcd = new Text("SHOOT!");
        tcd.setFill(Color.LIMEGREEN);
        root.getChildren().add(tcd);
        tcd.setFont(Font.font("Comic Sans MS", FontWeight.BOLD, 20));

        tcd.setLayoutX(5);
        tcd.setLayoutY(20);

        scene.setOnMouseClicked(e -> {

            root.requestFocus();

            if (!playerA || !canShoot) {
                return;
            }

            fireCurrentWeapon();
        });

        enemy = new Rectangle(30, 30);
        enemy.setLayoutX(player.getLayoutX() + 50);
        enemy.setLayoutY(player.getLayoutY());
        enemy.setFill(Color.RED);
        root.getChildren().add(enemy);
        enemy.toBack();

        player.setLayoutX(enemy.getLayoutX() - 200);

        t = new Text("Enemy HP: " + enemyHP);
        t.setLayoutX(enemy.getLayoutX());
        t.setLayoutY(enemy.getLayoutY() - 10);
        t.setFont(Font.font("Comic Sans MS"));
        root.getChildren().add(t);
        t.setVisible(true);

        t2 = new Text("HP: " + playerHP);
        t2.setLayoutX(tcd.getLayoutX());
        t2.setLayoutY(tcd.getLayoutY() + 30);
        t2.setFill(Color.LIME);
        t2.setFont(Font.font("Comic Sans MS", FontWeight.BOLD, 20));
        root.getChildren().add(t2);

        revive = new Button("REVIVE ENEMY?");
        revive.setLayoutX(enemy.getLayoutX());
        revive.setLayoutY(enemy.getLayoutY());

        revive.setOnAction(e -> {

            respawn2.play();
            Timeline a = new Timeline(new KeyFrame(Duration.seconds(1), e10 -> {
                enemyHP = 30;
                
                playerHP += 50;
                enemyA = true;
                root.getChildren().add(enemy);

                System.out.println("The enemy has been revived");
                t.setText("Enemy HP: " + enemyHP);
                root.getChildren().remove(revive);
            }));
            a.play();

        });

        scene.setOnKeyPressed(e -> {

            k.add(e.getCode());

            if (e.getCode() == KeyCode.DIGIT1) {
                switchWeapon(0);
            }

            if (e.getCode() == KeyCode.DIGIT2) {
                switchWeapon(1);
            }
            if (e.getCode() == KeyCode.DIGIT3) {
                switchWeapon(2);
            }
        });

        scene.setOnKeyReleased(e -> k.remove(e.getCode()));

        overlay = new Rectangle(PW, PH);
        overlay.setFill(Color.BLACK);
        overlay.setOpacity(0.8);
        root.getChildren().add(overlay);
        overlay.toFront();
        overlay.setVisible(false);

        dead = new Text("YOU DIED");
        dead.setFill(Color.RED);
        dead.setFont(Font.font("Comic Sans MS", FontWeight.BOLD, 40));
        dead.setLayoutX(PW / 2 - 150);
        dead.setLayoutY(PH / 2 - 50);
        root.getChildren().add(dead);
        dead.setVisible(false);
        dead.toFront();

        revivePlayer = new Button("Restart?");
        revivePlayer.setLayoutX(dead.getLayoutX());
        revivePlayer.setLayoutY(dead.getLayoutY() + 50);
        revivePlayer.setStyle(
                "-fx-background-color: #6b6b6b;"
                + "-fx-border-color: #2b2b2b;"
                + "-fx-border-width: 3;"
                + "-fx-text-fill: white;"
                + "-fx-font-family: 'Comic Sans MS';"
                + "-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 0;"
                + "-fx-border-radius: 0;"
                + "-fx-padding: 8 25 8 25;"
        );
        revivePlayer.setOnMouseEntered(e
                -> revivePlayer.setStyle(
                        "-fx-background-color: #7f7f7f;"
                        + "-fx-border-color: #2b2b2b;"
                        + "-fx-border-width: 3;"
                        + "-fx-text-fill: yellow;"
                        + "-fx-font-family: 'Comic Sans MS';"
                        + "-fx-font-size: 16px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 0;"
                        + "-fx-border-radius: 0;"
                        + "-fx-padding: 8 25 8 25;"
                )
        );

        revivePlayer.setOnMouseExited(e
                -> revivePlayer.setStyle(
                        "-fx-background-color: #6b6b6b;"
                        + "-fx-border-color: #2b2b2b;"
                        + "-fx-border-width: 3;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-family: 'Comic Sans MS';"
                        + "-fx-font-size: 16px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 0;"
                        + "-fx-border-radius: 0;"
                        + "-fx-padding: 8 25 8 25;"
                )
        );

        revivePlayer.setOnAction(e2 -> {
            playerA = true;
            playerHP = 100;
            enemyHP = 30;
            enemyA = true;

            player.setLayoutX(enemy.getLayoutX() - 200);
            player.setLayoutY(enemy.getLayoutY());
            overlay.setVisible(false);
            respawn.play();
            dead.setVisible(false);
            System.out.println("You have been revived");
            root.getChildren().remove(revivePlayer);
            root.getChildren().add(player);
        });

        Tghost = new Text("READY");
        Tghost.setFont(Font.font("Comic Sans MS", FontWeight.BOLD, 20));
        Tghost.setLayoutX(t2.getLayoutX());
        Tghost.setFill(Color.LIMEGREEN);
        Tghost.setLayoutY(t2.getLayoutY() + 20);
        root.getChildren().add(Tghost);

    }

    private void fireCurrentWeapon() {

        if (currentWeapon == null || !canShoot || !playerA) {
            return;
        }

        canShoot = false;

        if (playerShot != null) {
            playerShot.play();
        }

        List<Projectile> newProjectiles
                = currentWeapon.fire(
                        player.getLayoutX(),
                        player.getLayoutY(),
                        mx,
                        my
                );

        for (Projectile projectile : newProjectiles) {

            playerProjectiles.add(projectile);

            root.getChildren().add(
                    projectile.getShape()
            );
        }

        startWeaponCooldown();
    }

    private void startWeaponCooldown() {

        // Save the weapon values at the moment the shot is fired.
        double cooldownSeconds = currentWeapon.getCooldown();
        String firedWeaponName = currentWeapon.getName();

        canShoot = false;

        // Stop an older cooldown timeline if one somehow still exists.
        if (playerCooldownTimeline != null) {
            playerCooldownTimeline.stop();
        }

        long cooldownEndTime
                = System.nanoTime()
                + (long) (cooldownSeconds * 1_000_000_000L);

        tcd.setFill(Color.RED);
        tcd.setText(
                firedWeaponName
                + ": "
                + String.format("%.1f", cooldownSeconds)
                + "s"
        );

        playerCooldownTimeline = new Timeline(
                new KeyFrame(Duration.millis(100), event -> {

                    long currentTime = System.nanoTime();

                    double timeLeft
                            = (cooldownEndTime - currentTime)
                            / 1_000_000_000.0;

                    if (timeLeft > 0) {

                        tcd.setFill(Color.RED);

                        tcd.setText(
                                firedWeaponName
                                + ": "
                                + String.format("%.1f", timeLeft)
                                + "s"
                        );

                    } else {

                        canShoot = true;

                        tcd.setFill(Color.LIMEGREEN);
                        tcd.setText("READY!");

                        playerCooldownTimeline.stop();
                    }
                })
        );

        playerCooldownTimeline.setCycleCount(Timeline.INDEFINITE);
        playerCooldownTimeline.play();
    }

    private void createWeaponUI() {

        weaponIcon = new ImageView();
        weaponIcon.setFitWidth(50);
        weaponIcon.setFitHeight(50);
        weaponIcon.setPreserveRatio(true);
        weaponIcon.setLayoutX(PW - 60);
        weaponIcon.setLayoutY(10);

        weaponNameText = new Text();
        weaponNameText.setFont(
                Font.font("Comic Sans MS", FontWeight.BOLD, 16)
        );
        weaponNameText.setLayoutX(PW - 140);
        weaponNameText.setLayoutY(80);

        root.getChildren().addAll(weaponIcon, weaponNameText);

        updateWeaponUI();
    }

    private void switchWeapon(int weaponIndex) {

        if (weaponIndex < 0 || weaponIndex >= weapons.size()) {
            return;
        }

        currentWeaponIndex = weaponIndex;
        currentWeapon = weapons.get(currentWeaponIndex);

        updateWeaponUI();

        System.out.println(
                "Switched to: " + currentWeapon.getName()
        );
    }

    private void updateWeaponUI() {

        if (currentWeapon == null) {
            return;
        }

        weaponNameText.setText(
                currentWeapon.getName()
                + "\nBullets: "
                + currentWeapon.getBulletsPerShot()
        );

        try {
            Image image = new Image(
                    getClass()
                            .getResource(currentWeapon.getIconPath())
                            .toExternalForm()
            );

            weaponIcon.setImage(image);

        } catch (Exception exception) {
            System.out.println(
                    "Could not load weapon icon: "
                    + currentWeapon.getIconPath()
            );

            weaponIcon.setImage(null);
        }

    }

    private void createWeapons() {

        Sniper sniper = new Sniper();

        Weapon gun = new Weapon(
                "Gun",
                4, // damage
                2.0, // cooldown
                1, // bullets per shot
                0, // spread in degrees
                7, // bullet speed
                Color.BLACK, // bullet color
                "/img/firearm.png"
        );

        Weapon minigun = new Weapon(
                "Minigun",
                2, // damage per bullet
                4.0, // cooldown
                5, // bullets per shot
                6, // degrees between bullets
                8, // bullet speed
                Color.DARKORANGE, // bullet color
                "/img/minigun.png"
        );

        weapons.add(gun);
        weapons.add(minigun);
        weapons.add(sniper);

        currentWeaponIndex = 0;
        currentWeapon = weapons.get(currentWeaponIndex);
    }

    private void HPnDeathSystem() {
        t2.setText("HP: " + playerHP);

        if (playerHP <= 0 && playerA) {
            playerA = false;
            if (!dead2.isPlaying()) {
                dead2.play();
            }
            t2.setText("DEAD");
            t2.setFill(Color.RED);
            overlay.setVisible(true);
            dead.setVisible(true);

            if (!root.getChildren().contains(revivePlayer)) {
                root.getChildren().add(revivePlayer);
            }
            System.out.println("The enemy killed you " + "GAME OVER");

            root.getChildren().remove(player);
        }
        if (playerHP >= 80) {

            t2.setFill(Color.LIME);
        } else if (playerHP >= 40) {
            t2.setFill(Color.BURLYWOOD);
        } else {
            t2.setFill(Color.RED);
        }
    }

    private void enemyDeath() {

        t.setText("Enemy HP: " + enemyHP);
        t.setLayoutX(enemy.getLayoutX());
        t.setLayoutY(enemy.getLayoutY() - 10);

        if (enemyHP <= 0) {

            root.getChildren().remove(enemy);

            if (!root.getChildren().contains(revive)) {
                root.getChildren().add(revive);
            }
            revive.setLayoutX(enemy.getLayoutX());
            revive.setLayoutY(enemy.getLayoutY());

            enemyA = false;

            t.setText("lil bro died");

            System.out.println("You killed the enemy!!");

        }

    }

    private void movePlayer() {
        if (k.contains(KeyCode.W)) {
            player.setLayoutY(player.getLayoutY() - dis);
        }
        if (k.contains(KeyCode.S)) {
            player.setLayoutY(player.getLayoutY() + dis);
        }
        if (k.contains(KeyCode.A)) {
            player.setLayoutX(player.getLayoutX() - dis);
        }
        if (k.contains(KeyCode.D)) {
            player.setLayoutX(player.getLayoutX() + dis);
        }
    }

    private void GhostMode() {
        if (k.contains(KeyCode.SHIFT) && !gcd && !ghostmod) {

            gsl = 6;

            ghostmod = true;
            gcd = true;

            player.setOpacity(0.6);

            Tghost.setText("ACTIVE: " + gsl);
            Tghost.setFill(Color.ORANGE);

            healFactor = new Timeline(new KeyFrame(Duration.seconds(0.7), e14 -> {
                playerHP += 1;
            }));

            healFactor.setCycleCount(Timeline.INDEFINITE);
            healFactor.play();

            ghostTimer = new Timeline(
                    new KeyFrame(Duration.seconds(1), e -> {

                        gsl--;

                        if (gsl > 0) {

                            Tghost.setText("ACTIVE: " + gsl);

                        } else {

                            ghostmod = false;
                            player.setOpacity(1);

                            healFactor.stop();

                            SGC();
                        }

                    })
            );

            ghostTimer.setCycleCount(6);
            ghostTimer.play();
        }

    }

    private void moveEnemy() {

        if (!enemyA) {
            return;
        }

        enemyTurnTimer++;

        if (enemyTurnTimer >= 120) {

            double angle = Math.random() * Math.PI * 2;

            double speed = 2;

            enemyDX = Math.cos(angle) * speed;
            enemyDY = Math.sin(angle) * speed;

            enemyTurnTimer = 0;
        }

        double speed = 2;

        double length = Math.sqrt(enemyDX * enemyDX + enemyDY * enemyDY);

        enemyDX = (enemyDX / length) * speed;
        enemyDY = (enemyDY / length) * speed;

        enemy.setLayoutX(enemy.getLayoutX() + enemyDX);
        enemy.setLayoutY(enemy.getLayoutY() + enemyDY);

        if (enemy.getLayoutX() <= 0) {
            enemy.setLayoutX(0);
            enemyDX *= -1;
        }

        if (enemy.getLayoutX() + enemy.getWidth() >= PW) {
            enemy.setLayoutX(PW - enemy.getWidth());
            enemyDX *= -1;
        }

        if (enemy.getLayoutY() <= 0) {
            enemy.setLayoutY(0);
            enemyDY *= -1;
        }

        if (enemy.getLayoutY() + enemy.getHeight() >= PH) {
            enemy.setLayoutY(PH - enemy.getHeight());
            enemyDY *= -1;
        }

    }

    private void SGC() {
        gcdsl = 10;

        Tghost.setText("COOLDOWN: " + gcdsl);
        Tghost.setFill(Color.RED);

        Timeline cd = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {

                    gcdsl--;

                    if (gcdsl > 0) {

                        Tghost.setText("COOLDOWN: " + gcdsl);
                        Tghost.setFill(Color.RED);

                    } else {

                        gcd = false;
                        Tghost.setText("READY!");
                        Tghost.setFill(Color.LIMEGREEN);

                    }

                })
        );

        cd.setCycleCount(10);
        cd.play();
    }

    private void checkCollision() {
        if (!playerA) {
            return;

        }
        if (!enemyA) {
            return;
        }

        boolean touching = player.getBoundsInParent()
                .intersects(enemy.getBoundsInParent());

        int miss = (int) (Math.random() * 2);

        if (miss == 0 && touching && !wasTouching) {
            System.out.println("You sucesefully hit the enemy! ");
            enemyHP -= 5;
        } else if (miss == 1 && touching && !wasTouching) {
            playerHP -= 10;
            System.out.println("You missed and the enemy hit you!");

        }

        wasTouching = touching;
    }

    private void enemyShoot() {

        if (!enemyA || !playerA || !EcanShoot) {
            return;
        }

        if (enemyHP <= 10) {
            circleAttack();
            spreadAttack(5);
        } else if (enemyHP <= 20) {
            spreadAttack(0.4);
        } else {
            normalAttack();
        }
    }

    private void normalAttack() {
        if (!enemyA || !playerA || !EcanShoot) {
            return;
        }
        enemyShot.play();

        Circle bullet = new Circle(5);
        bullet.setFill(Color.RED);

        bullet.setLayoutX(enemy.getLayoutX() + enemy.getWidth() / 2);
        bullet.setLayoutY(enemy.getLayoutY() + enemy.getHeight() / 2);

        Ebullets.add(bullet);
        root.getChildren().add(bullet);

        double dx = player.getLayoutX()
                - (enemy.getLayoutX() + enemy.getWidth() / 2);

        double dy = player.getLayoutY()
                - (enemy.getLayoutY() + enemy.getHeight() / 2);

        double angle = Math.atan2(dy, dx);

        dx = Math.cos(angle);
        dy = Math.sin(angle);

        Edir.add(new double[]{dx, dy});

        ECD(0.3);

    }

    private void circleAttack() {

        if (!enemyA || !playerA || !EcanShoot) {
            return;
        }

        enemyShot.play();

        for (int i = 0; i < 20; i++) {

            Circle bullet = new Circle(5);
            bullet.setFill(Color.RED);

            bullet.setLayoutX(enemy.getLayoutX() + enemy.getWidth() / 2);
            bullet.setLayoutY(enemy.getLayoutY() + enemy.getHeight() / 2);

            Ebullets.add(bullet);
            root.getChildren().add(bullet);

            double angle = Math.toRadians(i * (360 / 20) + bulletRotation);
            bulletRotation += Math.random() * 30;

            double dx = Math.cos(angle);
            double dy = Math.sin(angle);

            Edir.add(new double[]{dx, dy});
        }
        ECD(0.5);

    }

    private void spreadAttack(double seconds) {
        if (!enemyA || !playerA || !EcanShoot) {
            return;
        }

        enemyShot.play();

        double dx = player.getLayoutX()
                - (enemy.getLayoutX() + enemy.getWidth() / 2);

        double dy = player.getLayoutY()
                - (enemy.getLayoutY() + enemy.getHeight() / 2);

        double angle = Math.atan2(dy, dx);

        for (int i = -1; i <= 1; i++) {

            double spreadAngle = angle + Math.toRadians(i * (Math.random() * 50));

            double bulletDx = Math.cos(spreadAngle);
            double bulletDy = Math.sin(spreadAngle);

            Circle bullet = new Circle(5);
            bullet.setFill(Color.RED);

            bullet.setLayoutX(
                    enemy.getLayoutX() + enemy.getWidth() / 2
            );
            bullet.setLayoutY(
                    enemy.getLayoutY() + enemy.getHeight() / 2
            );

            Ebullets.add(bullet);
            root.getChildren().add(bullet);

            Edir.add(new double[]{bulletDx, bulletDy});

        }
        ECD(seconds);
    }

    private void moveEnemyBullets() {

        for (int i = 0; i < Ebullets.size(); i++) {
            Circle bullet = Ebullets.get(i);
            double[] dirr = Edir.get(i);

            bullet.setLayoutX(
                    bullet.getLayoutX() + dirr[0] * 5);

            bullet.setLayoutY(
                    bullet.getLayoutY() + dirr[1] * 5
            );

            if (!playerA || ghostmod) {
                continue;
            }

            boolean shoot = bullet.getBoundsInParent().intersects(player.getBoundsInParent());

            if (shoot) {
                root.getChildren().remove(bullet);
                Ebullets.remove(i);
                Edir.remove(i);
                playerHP -= 10;
                i--;

            }

        }

    }

    private void bulletCol() {

        updatePlayerProjectiles();

    }

    private void updatePlayerProjectiles() {

        for (int i = playerProjectiles.size() - 1;
                i >= 0;
                i--) {

            Projectile projectile = playerProjectiles.get(i);

            projectile.move();

            if (projectile.isOutsideScreen(PW, PH)) {
                removePlayerProjectile(i);
                continue;
            }

            if (!enemyA) {
                continue;
            }

            boolean hitEnemy = projectile
                    .getShape()
                    .getBoundsInParent()
                    .intersects(
                            enemy.getBoundsInParent()
                    );

            if (hitEnemy) {

                enemyHP -= projectile.getDamage();

                removePlayerProjectile(i);
            }
        }
    }

    private void removePlayerProjectile(int index) {

        Projectile projectile
                = playerProjectiles.get(index);

        root.getChildren().remove(
                projectile.getShape()
        );

        playerProjectiles.remove(index);
    }

    private void ECD(double seconds) {

        EcanShoot = false;

        Timeline t = new Timeline(
                new KeyFrame(
                        Duration.seconds(seconds),
                        e -> EcanShoot = true
                )
        );

        t.play();
    }

    private void adjust() {

        double r = player.getRadius();

        if (player.getLayoutX() - r < 0) {
            player.setLayoutX(r);
        }

        if (player.getLayoutX() + r > PW) {
            player.setLayoutX(PW - r);
        }

        if (player.getLayoutY() - r < 0) {
            player.setLayoutY(r);
        }

        if (player.getLayoutY() + r > PH) {
            player.setLayoutY(PH - r);
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

}
