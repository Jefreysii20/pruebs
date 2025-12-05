package Proyect.IoTParkers.iam.application.internal.outboundservices.acl;

import Proyect.IoTParkers.profiles.interfaces.acl.ProfileContextFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExternalProfileService {
    @Autowired
    private ProfileContextFacade profileContextFacade;


    public Long createPartialProfile(Long userId, String firstName, String lastName) {
        return profileContextFacade.createPartialProfile(userId, firstName, lastName);
    }
}
