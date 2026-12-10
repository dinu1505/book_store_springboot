
package com.bookhaven.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bookhaven.model.ContactMessage;
import com.bookhaven.repository.ContactMessageRepository;

@Service
public class ContactMessageService {

    private final ContactMessageRepository contactMessageRepository;

    public ContactMessageService(
            ContactMessageRepository contactMessageRepository) {

        this.contactMessageRepository = contactMessageRepository;
    }

    // Save a customer contact message
    @Transactional
    public ContactMessage saveMessage(ContactMessage contactMessage) {

        contactMessage.setStatus("NEW");

        return contactMessageRepository.save(contactMessage);
    }

    // Get all contact messages
    public List<ContactMessage> getAllMessages() {

        return contactMessageRepository
                .findAllByOrderBySubmittedAtDesc();
    }

    // Get messages by status
    public List<ContactMessage> getMessagesByStatus(String status) {

        return contactMessageRepository
                .findByStatusOrderBySubmittedAtDesc(status);
    }

    // Search messages
    public List<ContactMessage> searchMessages(String keyword) {

        return contactMessageRepository
                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        keyword, keyword);
    }

    // Get message by ID
    public ContactMessage getMessageById(Long id) {

        return contactMessageRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Contact message not found!"));
    }
    @Transactional
    public ContactMessage saveMessageStatus(ContactMessage contactMessage) {
        return contactMessageRepository.save(contactMessage);
    }
}
