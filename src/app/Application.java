package app;

import game.Game;
import game.InvalidMoveException;
import game.board.Position;
import game.character.ActionNotAllowedException;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;
import ui.GameFrame;

public class Application implements GameFrame.Actions {
    private Game game;
    private GameFrame window;

    void init() {
        game = new Game();
    }

    void run() {
        SwingUtilities.invokeLater(() -> {
            window = new GameFrame(game.snapshot(), this);
            window.setVisible(true);
        });
    }

    @Override
    public void selectCharacter(Position position) {
        perform(() -> {
            game.selectCharacter(position);
            return "";
        });
    }

    @Override
    public void move(Position destination) {
        perform(() -> {
            game.move(destination);
            return "Movement complete.";
        });
    }

    @Override
    public void attack(Position target) {
        perform(() -> {
            Game.AttackResult result = game.attack(target);
            return "Dealt " + result.damage() + " damage." + elimination(result.eliminated());
        });
    }

    @Override
    public void useSpecial(Position target) {
        perform(() -> {
            Game.SpecialResult result = game.useSpecial(target);
            return result.message() + elimination(result.eliminated());
        });
    }

    @Override
    public void defend() {
        perform(() -> {
            game.defend();
            return "Defending.";
        });
    }

    @Override
    public void useItem(int index) {
        perform(() -> game.useItem(index));
    }

    @Override
    public void transferItem(int index, Position target) {
        perform(() -> game.transferItem(index, target));
    }

    @Override
    public void pass() {
        perform(() -> {
            game.pass();
            return "Turn passed.";
        });
    }

    private void perform(Supplier<String> operation) {
        String message;
        try {
            message = operation.get();
        } catch (ActionNotAllowedException | InvalidMoveException error) {
            window.showError(error.getMessage());
            return;
        }
        window.render(game.snapshot(), message);
    }

    private static String elimination(Game.CharacterState eliminated) {
        return eliminated == null ? ""
                : " Player " + eliminated.owner() + "'s " + eliminated.type() + " was eliminated.";
    }
}
