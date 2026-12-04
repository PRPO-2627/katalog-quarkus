package si.unilj.fri.prpo.cdi;


import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PetekTest {

    @Test
    void name1() {
        System.out.println("ena");
        assertEquals(2, 2);
    }

    @Disabled
    void name() {
        System.out.println("izpis v konzolo ");
    }
}
