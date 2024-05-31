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
import org.assertj.swing.timing.Condition;
import org.assertj.swing.timing.Pause;
import org.javatuples.Pair;
import org.junit.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.Collection;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class GameRunTest extends AssertJSwingJUnitTestCase
{
    private FrameFixture currentFrame;
    MenuManager menuManager;
    TestAIPlayer aiPlayer;
    Boolean showCase = true;

    Condition myTurnCondition= new Condition("Wait for 'End move' button to be enabled") {
    public boolean test() {
        return isButtonEnabled("End move");
    };};

    @Override
    protected void onSetUp()
    {
        IMessageBroker broker = new MessageBroker();
        IPublisher publisher = new ConcretePublisher(broker);
        IImageHandler imageHandler = new ImageHandler();
        menuManager = new MenuManager(broker, publisher, imageHandler);
        menuManager.LaunchArimaa();
    }


    /***
     * Test the AI game process
     */
    @Test
    public void testGameProcessAI()
    {
        int moveNum = 1;
        //Refresh screen
        screenRefresh();

        clickButtonByName("Play with AI");
        screenRefresh();

        assertTrue(menuManager.getGameCreator().isAgainstAI());

        assertTrue(isButtonEnabled("Start game"));
        assertTrue(isButtonEnabled("Return to menu"));
        assertTrue(isButtonEnabled("End move"));

        clickButtonByName("Start game");
        assertFalse(isButtonEnabled("Start game"));

        //Create pseudo player
        createPseudoPlayer();

        //Play game
        boolean quit = false;
        for (int i = 0; i < moveNum && !quit; i++) {
            Pause.pause(myTurnCondition);

            quit = simulateMove();

            if(!quit) {
                clickButtonByName("End move");
            }

            assertFalse(isButtonEnabled("End move"));
        }

        if(showCase) Pause.pause(500);

        clickButtonByName("Return to menu");
    }

    /***
     * Test the two player game process
     */
    @Test
    public void testGameProcessTwoPlayers()
    {
        int moveNum = 1;
        //Refresh screen
        screenRefresh();

        clickButtonByName("Play together");
        screenRefresh();

        assertFalse(menuManager.getGameCreator().isAgainstAI());

        assertTrue(isButtonEnabled("Start game"));
        assertTrue(isButtonEnabled("Return to menu"));
        assertTrue(isButtonEnabled("End move"));

        clickButtonByName("Start game");
        assertFalse(isButtonEnabled("Start game"));

        //Create pseudo player
        createPseudoPlayer();
        aiPlayer.setColorSwitch();

        //Play game
        boolean quit = false;
        for (int i = 0; i < moveNum*2 && !quit; i++) {
            quit = simulateMove();

            if(!quit) {
                clickButtonByName("End move");
            }

            //assert that we switched turns
            assertFalse(simulateMove());
            aiPlayer.setColorSwitch();
        }

        if(showCase) Pause.pause(500);

        clickButtonByName("Return to menu");
    }

    /***
     * Test the game records watching
     */
    @Test
    public void testRandomReplayWatching()
    {
        screenRefresh();

        clickButtonByName("Game records");

        screenRefresh();

        Collection<JButton> records = robot().finder().findAll(currentFrame.target(), matcher);
        //assertAll(records.stream().map(button -> () -> assertTrue(isButtonEnabled(button.getText()))));
        records.stream().filter(button -> !button.getText().contains("Return to menu")).collect(Collectors.toList());

        Optional<JButton> randomReplayButtonOptional = records.stream().findAny();

        if(randomReplayButtonOptional.isPresent())
        {
            JButton randomReplayButton = randomReplayButtonOptional.get();
            JButtonFixture randomReplayButtonFixture = new JButtonFixture(robot(), randomReplayButton);
            randomReplayButtonFixture.click();

            //assert if correct file was opened
            assertEquals( getNameByDate(randomReplayButton.getText()),menuManager.getFileNameIfPlayingRecording());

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
     * Test
     * proper handling of the time limit
     */
    @Test
    public void testTimeLimit()
    {
        int time = 3;
        //Refresh screen
        screenRefresh();

        currentFrame.textBox(Constants.nameTimerBaseText).enterText(String.valueOf(time));

        screenRefresh();
        clickButtonByName("Play with AI");
        screenRefresh();

        assertTrue(menuManager.getGameCreator().isAgainstAI());
        assertTrue(isButtonEnabled("Start game"));
        assertTrue(isButtonEnabled("Return to menu"));
        assertTrue(isButtonEnabled("End move"));

        clickButtonByName("Start game");
        assertFalse(isButtonEnabled("Start game"));

        Pause.pause(myTurnCondition);

        Pause.pause(time*1000);


        screenRefresh();
        assertFalse(isButtonEnabled("End move"));
        JTextArea notifBox = findComponentByName(Constants.nameNotificationBox, JTextArea.class);
        String notifBoxText = notifBox.getText();

        assertTrue(notifBoxText.contains("Winner is Gold player") ||
                    notifBoxText.contains("Winner is Silver player"),
                    "The expected winner announcement is not present");

        if(showCase) Pause.pause(500);

        clickButtonByName("Return to menu");
    }


    //get name of replay by its date of creation
    private String getNameByDate(String date)
    {
        File folder = new File(Constants.REPLAYS_PATH);
        File[] replays = folder.listFiles();
        String filename = null;

        if (replays==null)
            return null;

        for (var replay : replays)
        {
            String curFile = replay.getName();
            String filenameWithoutExtension = curFile.split("\\.")[0];
            long time=0;
            try
            {
                time = Long.parseLong(filenameWithoutExtension);
            }
            catch (NumberFormatException e)
            {
                continue;
            }
            Date currentDate = new Date(time);

           if(date.equals(currentDate.toString()))
           {
               filename = curFile;
               break;
           }

        }

        return filename;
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

    private <T extends JComponent> T findComponentByName(String name, Class<T> componentClass) {
        return componentClass.cast(robot().finder().find(new GenericTypeMatcher<>(componentClass) {
            @Override
            protected boolean isMatching(T component) {
                return name.equals(component.getName());
            }
        }));
    }

}