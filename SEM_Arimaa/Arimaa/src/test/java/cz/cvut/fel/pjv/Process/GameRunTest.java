package cz.cvut.fel.pjv.Process;

import cz.cvut.fel.pjv.Controllers.GameLogicControllers.MoveHandler;
import cz.cvut.fel.pjv.Controllers.MessageControllers.ConcretePublisher;
import cz.cvut.fel.pjv.Controllers.MessageControllers.IMessageBroker;
import cz.cvut.fel.pjv.Controllers.MessageControllers.IPublisher;
import cz.cvut.fel.pjv.Controllers.MessageControllers.MessageBroker;
import cz.cvut.fel.pjv.Controllers.ViewManagers.MenuManager;
import cz.cvut.fel.pjv.Models.BoardField;
import cz.cvut.fel.pjv.Models.BoardModel;
import cz.cvut.fel.pjv.Models.Color;
import cz.cvut.fel.pjv.Models.MoveInfo;
import cz.cvut.fel.pjv.utils.Constants;
import cz.cvut.fel.pjv.utils.IImageHandler;
import cz.cvut.fel.pjv.utils.ImageHandler;
import org.assertj.swing.core.GenericTypeMatcher;
import org.assertj.swing.core.MouseButton;
import org.assertj.swing.core.matcher.JButtonMatcher;
import org.assertj.swing.dependency.jsr305.Nonnull;
import org.assertj.swing.finder.WindowFinder;
import org.assertj.swing.fixture.FrameFixture;
import org.assertj.swing.fixture.JButtonFixture;
import org.assertj.swing.junit.testcase.AssertJSwingJUnitTestCase;
import org.assertj.swing.timing.Pause;
import org.javatuples.Pair;
import org.junit.Test;

import javax.swing.*;
import java.awt.*;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;

public class GameRunTest extends AssertJSwingJUnitTestCase
{
    private FrameFixture currentFrame;
    MenuManager menuManager;
    TestAIPlayer aiPlayer;
    Boolean showCase = false;

    @Override
    protected void onSetUp()
    {
        IMessageBroker broker = new MessageBroker();
        IPublisher publisher = new ConcretePublisher(broker);
        IImageHandler imageHandler = new ImageHandler();
        menuManager = new MenuManager(broker, publisher, imageHandler);
        menuManager.LaunchArimaa();

    }

    @Test
    public void testGameProcess()
    {
        int moveNum = 1;
        //Refresh screen
        screenRefresh();

        clickButtonByName("Play with AI");
        screenRefresh();
        clickButtonByName("Start game");

        //Create pseudo player
        createPseudoPlayer();

        //Play game
        boolean quit = false;
        for (int i = 0; i < moveNum && !quit; i++) {
            while (!isButtonEnabled("End move")) {
                Pause.pause(500);

            }

            quit = simulateMove();

            if(!quit) {
                clickButtonByName("End move");
            }
        }

        if(showCase) Pause.pause(500);

        clickButtonByName("Return to menu");
    }

    @Test
    public void testRandomReplayWatching()
    {
        screenRefresh();

        clickButtonByName("Game records");

        screenRefresh();
        Collection<JButton> records = robot().finder().findAll(currentFrame.target(), matcher);
        records.stream().filter(button -> !button.getText().contains("Return to menu")).collect(Collectors.toList());

        Optional<JButton> randomReplayButtonOptional = records.stream().findAny();

        if(randomReplayButtonOptional.isPresent())
        {
            JButton randomReplayButton = randomReplayButtonOptional.get();
            JButtonFixture randomReplayButtonFixture = new JButtonFixture(robot(), randomReplayButton);

            randomReplayButtonFixture.click();

            screenRefresh();

            while(isButtonEnabled("Next move"))
            {
                if(showCase) Pause.pause(500);
                robot().waitForIdle();
                clickButtonByName("Next move");
            }
        }
        else
        {
            System.out.println("No replays found");
        }

        clickButtonByName("Return to menu");

        screenRefresh();
        if(showCase) Pause.pause(500);
    }


    /***
     * Simulate human like move by AI player
     * the return to insure than if no moves were found we quit game immediately
     */
    private boolean simulateMove()
    {

        //get move from AI player
        MoveInfo moveInfo = aiPlayer.getOneAvailableMove();
        if(moveInfo == null)
        {
            System.out.println("No available moves");
            return true;
        }

        //calculate coordinates of the move
        BoardField startField = moveInfo.startField();
        BoardField endField = moveInfo.endField();

        Pair<Integer, Integer> coorFrom = getCoorFromIndex(startField.getIndex());
        Pair<Integer, Integer> coorTo = getCoorFromIndex(endField.getIndex());

        //simulate human interaction
        robot().moveMouse(currentFrame.target(), new Point(coorFrom.getValue0(), coorFrom.getValue1()));
        robot().pressMouse(MouseButton.LEFT_BUTTON);
        if(showCase) Pause.pause(500);
        robot().moveMouse(currentFrame.target(), new Point(coorTo.getValue0(), coorTo.getValue1()));
        robot().releaseMouseButtons();
        if(showCase) Pause.pause(500);


        return false;
    }

    //get the center of the square from the index
    private Pair<Integer, Integer> getCoorFromIndex(int index)
    {
        int x = index % Constants.BOARD_SIZE * Constants.SQUARE_SIZE + Constants.SQUARE_SIZE / 2;
        int y = index / Constants.BOARD_SIZE * Constants.SQUARE_SIZE + Constants.SQUARE_SIZE / 3;
        return new Pair<>(x, y);
    }

    //Create pseudo player that will provide possible moves for simulating the game
    private void createPseudoPlayer()
    {
        BoardModel board = menuManager.getGameCreator().getBoardModel();
        Color playerColor = menuManager.getGameCreator().getPlayerColor();

        aiPlayer = new TestAIPlayer(playerColor, board, new MoveHandler(board,null ));
    }

    //Refresh screen
    private void screenRefresh()
    {
        robot().waitForIdle();
        findFrameByName("Arimaa");
    }


    //set current frame in the test class to ensure correct location of swing components
    private void findFrameByName(String name)
    {
        currentFrame = WindowFinder.findFrame(new GenericTypeMatcher<>(Frame.class)
        {
            @Override
            protected boolean isMatching(@Nonnull Frame frame)
            {
                return name.equals(frame.getTitle()) && frame.isShowing();
            }
        }).using(robot());
    }


    // Get Jbutton by name
    private JButtonFixture getButtonByName(String name)
    {
        robot().waitForIdle(); // wait for the EDT to become idle
        return currentFrame.button(JButtonMatcher.withText(name));
    }

    //Checks if button is enabled
    private boolean isButtonEnabled(String name)
    {
        JButtonFixture endMoveButton = getButtonByName(name);
        return endMoveButton.target().isEnabled();
    }

    private void clickButtonByName(String name)
    {
        JButtonFixture button = getButtonByName(name);
        button.click();
    }

    GenericTypeMatcher<JButton> matcher = new GenericTypeMatcher<>(JButton.class) {
        @Override
        protected boolean isMatching(JButton button) {
            return true;
        }
    };


}