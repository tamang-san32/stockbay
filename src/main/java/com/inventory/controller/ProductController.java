package com.inventory.controller;

import com.inventory.entity.Product;
import com.inventory.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ---------- Home ----------
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("totalProducts", service.countProducts());
        model.addAttribute("totalUnits", service.totalUnits());
        model.addAttribute("lowStock", service.lowStockCount());
        model.addAttribute("totalValue", service.totalValue());
        return "home";
    }

    // ---------- Add item ----------
    @GetMapping("/products/add")
    public String addForm(Model model) {
        model.addAttribute("product", new Product());
        return "add";
    }

    @PostMapping("/products/add")
    public String add(@Valid @ModelAttribute("product") Product product, BindingResult result,
                      RedirectAttributes redirect) {
        if (!result.hasFieldErrors("productNumber") && service.numberExists(product.getProductNumber())) {
            result.rejectValue("productNumber", "duplicate", "This product number already exists");
        }
        if (result.hasErrors()) return "add";
        service.save(product);
        redirect.addFlashAttribute("success", "Added " + product.getProductName() + " to the inventory.");
        return "redirect:/products/report";
    }

    // ---------- Update item ----------
    @GetMapping("/products/update")
    public String updateList(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", service.search(q));
        model.addAttribute("q", q);
        return "update-list";
    }

    @GetMapping("/products/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", service.findById(id));
        return "update";
    }

    @PostMapping("/products/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("product") Product form,
                       BindingResult result, RedirectAttributes redirect) {
        Product existing = service.findById(id);
        if (result.hasFieldErrors("productName") || result.hasFieldErrors("quantity") || result.hasFieldErrors("price")) {
            form.setId(id);
            form.setProductNumber(existing.getProductNumber());
            return "update";
        }
        existing.setProductName(form.getProductName());
        existing.setCategory(form.getCategory());
        existing.setQuantity(form.getQuantity());
        existing.setPrice(form.getPrice());
        service.save(existing);
        redirect.addFlashAttribute("success", "Updated " + existing.getProductName() + ".");
        return "redirect:/products/report";
    }

    // ---------- Delete item ----------
    @GetMapping("/products/delete")
    public String deleteList(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", service.search(q));
        model.addAttribute("q", q);
        return "delete";
    }

    @PostMapping("/products/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Product p = service.findById(id);
        service.delete(id);
        redirect.addFlashAttribute("success", "Deleted " + p.getProductName() + ".");
        return "redirect:/products/delete";
    }

    // ---------- Report ----------
    @GetMapping("/products/report")
    public String report(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", service.search(q));
        model.addAttribute("q", q);
        model.addAttribute("lowLimit", ProductService.LOW_STOCK_LIMIT);
        return "report";
    }
}
