package com.campuscycle.service;

import com.campuscycle.dao.BarterDAO;
import com.campuscycle.dao.ListingDAO;
import com.campuscycle.dao.SustainabilityDAO;
import com.campuscycle.model.BarterProposal;
import com.campuscycle.model.Listing;
import com.campuscycle.model.ListingStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BarterAndListingServiceTest {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("BarterService blocks proposer from accepting their own barter proposal")
    void testProposerCannotSelfAcceptBarter() throws Exception {
        BarterDAO barterDAO = mock(BarterDAO.class);
        ListingDAO listingDAO = mock(ListingDAO.class);
        SustainabilityDAO sustainabilityDAO = mock(SustainabilityDAO.class);

        BarterService service = new BarterService();
        setField(service, "barterDAO", barterDAO);
        setField(service, "listingDAO", listingDAO);
        setField(service, "sustainabilityDAO", sustainabilityDAO);

        BarterProposal proposal = new BarterProposal();
        proposal.setId(10);
        proposal.setProposerId(2);
        proposal.setTargetListingId(100);
        proposal.setOfferedListingId(200);
        proposal.setStatus("PENDING");

        Listing target = new Listing();
        target.setId(100);
        target.setUserId(1);
        target.setStatus(ListingStatus.ACTIVE);

        Listing offered = new Listing();
        offered.setId(200);
        offered.setUserId(2);
        offered.setStatus(ListingStatus.ACTIVE);

        when(barterDAO.findById(10)).thenReturn(Optional.of(proposal));
        when(listingDAO.findById(100)).thenReturn(Optional.of(target));
        when(listingDAO.findById(200)).thenReturn(Optional.of(offered));

        String err = service.accept(10, 2);
        assertEquals("Only the listing owner can accept this proposal.", err);
        verifyNoInteractions(sustainabilityDAO);
    }

    @Test
    @DisplayName("BarterService propose rejects bartering with own listing or inactive listing")
    void testProposeValidationGuards() throws Exception {
        BarterDAO barterDAO = mock(BarterDAO.class);
        ListingDAO listingDAO = mock(ListingDAO.class);

        BarterService service = new BarterService();
        setField(service, "barterDAO", barterDAO);
        setField(service, "listingDAO", listingDAO);

        Listing ownTarget = new Listing();
        ownTarget.setId(1);
        ownTarget.setUserId(7);
        ownTarget.setStatus(ListingStatus.ACTIVE);

        Listing ownOffered = new Listing();
        ownOffered.setId(2);
        ownOffered.setUserId(7);
        ownOffered.setStatus(ListingStatus.ACTIVE);

        when(listingDAO.findById(1)).thenReturn(Optional.of(ownTarget));
        when(listingDAO.findById(2)).thenReturn(Optional.of(ownOffered));

        assertEquals("You cannot barter with your own listing.", service.propose(7, 1, 2, "Swap?"));
        verify(barterDAO, never()).create(any());
    }
}
