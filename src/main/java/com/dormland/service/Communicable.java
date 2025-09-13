// src/main/java/com/dormland/service/Communicable.java
package com.dormland.service;

import com.dormland.model.User;
import com.dormland.model.Message;

public interface Communicable {

    Message sendMessage(User sender, User receiver, String content, boolean isAnonymous);

    Message[] receiveMessage(User u1, User u2);
}
