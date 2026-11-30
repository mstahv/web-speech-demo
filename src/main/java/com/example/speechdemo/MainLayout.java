package com.example.speechdemo;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;

@Layout
public class MainLayout extends AppLayout {

    public MainLayout() {
        addToNavbar(new DrawerToggle(), new H1("Talking to a Vaadin app") {{
            // Quieter than the page headings, and one line on a phone
            getStyle().setFontSize("var(--aura-font-size-xl, 1.125rem)").setMargin("0");
        }});
        addToDrawer(new SideNav() {{
            for (DemoPage page : DemoPage.values()) {
                addItem(new SideNavItem(page.title, page.view, page.icon.create()));
            }
        }});
    }
}
