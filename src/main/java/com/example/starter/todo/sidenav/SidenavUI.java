package com.example.starter.todo.sidenav;

import com.example.starter.todo.customUploader.UploadUI;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Route;


@Route("sidenav")
public class SidenavUI extends VerticalLayout {

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);

        VerticalLayout layout = new VerticalLayout();

        SideNav messagesNav = new SideNav();
        messagesNav.setLabel("Messages");
        messagesNav.addItem(new SideNavItem("Inbox", UploadUI.class,
                VaadinIcon.INBOX.create()));
        messagesNav.addItem(new SideNavItem("Sent", UploadUI.class,
                VaadinIcon.PAPERPLANE.create()));
        messagesNav.addItem(new SideNavItem("Trash", UploadUI.class,
                VaadinIcon.TRASH.create()));

        SideNav adminNav = new SideNav();
        adminNav.setLabel("Admin");
        adminNav.setCollapsible(true);
        adminNav.addItem(new SideNavItem("Users", UploadUI.class,
                VaadinIcon.GROUP.create()));
        adminNav.addItem(new SideNavItem("Permissions",UploadUI.class,
                VaadinIcon.KEY.create()));

        layout.add(messagesNav);
        layout.add(adminNav);
        add(layout);
    }
}
