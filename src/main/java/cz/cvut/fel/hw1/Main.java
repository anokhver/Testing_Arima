package cz.cvut.fel.hw1;

public class Main
{
    public static void main(String[] args)
    {
        System.out.println("Hello world!");
    }

    public static int factorial(int n)
    {
        int result=1,i=1;
        while(i<=n){
            result=result*i;
            i++;
        }

        return result;
    }
}