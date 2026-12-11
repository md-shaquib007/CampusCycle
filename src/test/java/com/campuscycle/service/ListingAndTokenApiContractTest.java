package com.campuscycle.service;

import com.campuscycle.dao.ListingDAO;
import com.campuscycle.dao.ListingFilter;
import com.campuscycle.dao.WishlistDAO;
import com.campuscycle.model.*;
import com.campuscycle.util.TokenUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListingAndTokenApiContractTest {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("ListingService hydrates wishlisted flag for logged-in student search and detail")
    void testListingServiceSearchAndDetailWishlist() throws Exception {
        ListingDAO listingDAO = mock(ListingDAO.class);
        WishlistDAO wishlistDAO = mock(WishlistDAO.class);

        ListingService service = new ListingService();
        setField(service, "listingDAO", listingDAO);
        setField(service, "wishlistDAO", wishlistDAO);

        Listing item = new Listing();
        item.setId(5);
        item.setTitle("Casio fx-991EX");
        item.setPrice(new BigDecimal("18.00"));
        item.setListingType(ListingType.SELL);
        item.setStatus(ListingStatus.ACTIVE);

        ListingFilter filter = new ListingFilter();
        when(listingDAO.search(filter)).thenReturn(List.of(item));
        when(listingDAO.findById(5)).thenReturn(Optional.of(item));
        when(wishlistDAO.exists(42, 5)).thenReturn(true);

        List<Listing> results = service.search(filter, 42);
        assertEquals(1, results.size());
        assertTrue(results.get(0).isWishlisted());

        Optional<Listing> detail = service.getById(5, 42);
        assertTrue(detail.isPresent());
        assertTrue(detail.get().isWishlisted());
    }

    @Test
    @DisplayName("ListingType and ConditionType handle lowercase and reject invalid values cleanly")
    void testEnumParsingSafety() {
        assertThrows(IllegalArgumentException.class, () -> ListingType.fromString("INVALID_TYPE"));
        assertEquals(ListingType.BARTER, ListingType.fromString("barter"));
        assertEquals(ConditionType.GOOD, ConditionType.fromString(null));
    }

    @Test
    @DisplayName("TokenUtil generates distinct cryptographically random API tokens")
    void testRandomTokensUnique() {
        String t1 = TokenUtil.generateToken();
        String t2 = TokenUtil.generateToken();
        assertNotNull(t1);
        assertFalse(t1.isBlank());
        assertNotEquals(t1, t2);
    }
}
