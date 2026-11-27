package king;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import king.model.Rank;
import king.model.Trick;
import king.rules.Contract;
import king.rules.NoHeartsContract;
import king.rules.NoKingContract;
import king.rules.NoLastTwoContract;
import king.rules.NoTricksContract;
import king.rules.PerCardContract;
import king.rules.TakeTricksContract;
import org.junit.jupiter.api.Test;

class ContractTest {

    private static Trick trick(String cards) {
        Trick t = new Trick(null);
        var list = TestUtil.cards(cards);
        for (int i = 0; i < list.size(); i++) {
            t.add(i, list.get(i));
        }
        return t;
    }

    @Test
    void noTricksGivesMinusTwo() {
        assertEquals(-2, new NoTricksContract().points(trick("7S 8S 9S 10S"), 0));
    }

    @Test
    void noHeartsCountsHeartCards() {
        assertEquals(-4, new NoHeartsContract().points(trick("7H 8H 9S 10S"), 0));
        assertEquals(0, new NoHeartsContract().points(trick("7S 8S 9S 10S"), 0));
    }

    @Test
    void perCardContractCountsMatchingCards() {
        Contract queens = new PerCardContract("Дамы", c -> c.rank() == Rank.QUEEN ? -4 : 0);
        assertEquals(-8, queens.points(trick("QS QH 9S 10S"), 0));
    }

    @Test
    void lastTwoPenaltyOnlyForLastTwoTricks() {
        Contract c = new NoLastTwoContract();
        Trick t = trick("7S 8S 9S 10S");
        assertEquals(0, c.points(t, 5));
        assertEquals(-8, c.points(t, 6));
        assertEquals(-8, c.points(t, 7));
    }

    @Test
    void kingPenaltyOnlyForKingOfHearts() {
        assertEquals(-16, new NoKingContract().points(trick("KH 8S 9S 10S"), 0));
        assertEquals(0, new NoKingContract().points(trick("KS 8H 9S 10S"), 0));
    }

    @Test
    void takeTricksRewardsAndUsesTrump() {
        Contract c = new TakeTricksContract(1);
        assertEquals(3, c.points(trick("7S 8S 9S 10S"), 0));
        assertTrue(c.usesTrump());
    }

    @Test
    void standardSetHasTenContractsAndFourWithTrump() {
        var all = Contract.standardTen();
        assertEquals(10, all.size());
        assertEquals(4, all.stream().filter(Contract::usesTrump).count());
    }
}
