package com.arthur.switchboard.service;

import com.arthur.switchboard.dto.ApplicationRequest;
import com.arthur.switchboard.dto.ApplicationResponse;
import com.arthur.switchboard.entity.Application;
import com.arthur.switchboard.exception.ApplicationAlreadyExistsException;
import com.arthur.switchboard.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public ApplicationResponse createApplication(ApplicationRequest request) {

        if (applicationRepository.existsByName(request.name())) {
            throw new ApplicationAlreadyExistsException(
                    "Já existe uma aplicação com esse nome." + request.name()
            );
        }

        Application application = new Application();
        application.setName(request.name());

        Application savedApplication = applicationRepository.save(application);

        return new ApplicationResponse(
                savedApplication.getId(),
                savedApplication.getName()
        );
    }
}