package Proyect.IoTParkers.profiles.application.internal.outboundservices.acl;

import Proyect.IoTParkers.iam.interfaces.acl.IamContextFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ExternalIamService {
    @Autowired
    private IamContextFacade iamContextFacade;


    public boolean userExistsByUserId(Long userId) {
        return iamContextFacade.userExistsById(userId);
    }
}
