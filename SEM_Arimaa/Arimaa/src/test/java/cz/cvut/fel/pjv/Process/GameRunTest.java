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

import java.awt.*;
import java.lang.reflect.InvocationTargetException;

public class GameRunTest extends AssertJSwingJUnitTestCase
{
    private FrameFixture currentFrame;
    MenuManager menuManager;
    TestAIPlayer aiPlayer;

    @Override
    protected void onSetUp()
    {
        // SwingUtilities.invokeLater(() -> {
        IMessageBroker broker = new MessageBroker();
        IPublisher publisher = new ConcretePublisher(broker);
        IImageHandler imageHandler = new ImageHandler();
        menuManager = new MenuManager(broker, publisher, imageHandler);
        menuManager.LaunchArimaa();
        // });
    }

    @Test
    //@ValueSource(ints = {1})
    public void testGameProcess() throws InterruptedException, InvocationTargetException
    {
        //Refresh screen
        screenRefresh();

        //Chose play with AI
        JButtonFixture aiPlayButton = getButtonByName("Play with AI");
        aiPlayButton.click();

        //Refresh screen
        screenRefresh();

        //Start game
        JButtonFixture startButton = getButtonByName("Start game");
        startButton.click();

        //Create pseudo player
        createPseudoPlayer();

        //Play game
        boolean quit = false;
        for (int i = 0; i < 4 && !quit; i++) {
            while (!isButtonEnabled("End move")) {
                Pause.pause(500);

            }

            //robot().waitForIdle();
            quit = simulateMove();

            if(!quit) {
                JButtonFixture endMove = getButtonByName("End move");
                endMove.click();
            }
        }

        Pause.pause(5000);

        //Exit game
        JButtonFixture exitButton = getButtonByName("Return to menu");
        exitButton.click();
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
        Pause.pause(500);
        robot().moveMouse(currentFrame.target(), new Point(coorTo.getValue0(), coorTo.getValue1()));
        robot().releaseMouseButtons();
        Pause.pause(500);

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

        aiPlayer = new TestAIPlayer(playerColor, board, new MoveHandler(board, null));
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
        currentFrame = WindowFinder.findFrame(new GenericTypeMatcher<Frame>(Frame.class)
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
        JButtonFixture endMoveButton = getButtonByName("End move");
        return endMoveButton.target().isEnabled();
    }




}