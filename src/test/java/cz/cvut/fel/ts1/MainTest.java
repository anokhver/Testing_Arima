package cz.cvut.fel.ts1;

import cz.cvut.fel.hw1.Main;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MainTest
{
    @Test
    public void factorial_validInput_integerResponse()
    {
        int inputValue = 1;
        int expectedValue = 1;

        int result = Main.factorial(inputValue);

        Assertions.assertEquals(expectedValue, result);
    }

}

